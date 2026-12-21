"""
Planejador e Organizador de Observações Astronômicas (Streamlit + Astropy + Astroplan)
======================================================================================
Lê dados de `Observacoes_Astro.xlsx` (3 abas: objetos, observatorios, observacoes)
com estrutura preparada para migração direta ao Google Sheets via `st-gsheets-connection`.
"""

from __future__ import annotations

import datetime as dt
import os
from pathlib import Path
from typing import Dict, List, Optional, Tuple

import astropy.units as u
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
import plotly.express as px
import streamlit as st
from astroplan import FixedTarget, Observer
from astropy.coordinates import AltAz, EarthLocation, SkyCoord, get_sun
from astropy.time import Time

# ==============================================================================
# CONFIGURAÇÕES GERAIS
# ==============================================================================
st.set_page_config(
    page_title="AstroPlan — Observações Astronômicas",
    page_icon="🔭",
    layout="wide",
    initial_sidebar_state="collapsed",
)

EXCEL_PATH = Path("Observacoes_Astro.xlsx")
# Altere para True após configurar [connections.gsheets] em .streamlit/secrets.toml
USE_GSHEETS = False

OBS_COLS = [
    "id_obs",
    "objeto",
    "data_obs",
    "observatorio",
    "telescopio",
    "instrumento",
    "filtros",
    "tempo_exposicao_s",
    "observador",
    "notas",
    "dia",
    "mes",
    "ano",
    "projeto",
    "link_observatorio",
    "link_fonte",
    "periodo_observado",
    "tempo_observado_h",
]

OBJ_COLS = [
    "id_objeto",
    "nome",
    "ra",
    "dec",
    "tipo",
    "magnitude",
    "observatorios_observados",
    "link_fonte",
    "tempo_total_obs_h",
]

SITE_COLS = [
    "nome",
    "latitude",
    "longitude",
    "altitude_m",
    "telescopios",
    "link_fonte",
]


# ==============================================================================
# CARREGAMENTO, LIMPEZA E SALVAMENTO DE DADOS
# ==============================================================================
def _seed_defaults() -> Tuple[pd.DataFrame, pd.DataFrame, pd.DataFrame]:
    """Dados reais iniciais caso Observacoes_Astro.xlsx ainda não esteja presente."""
    objetos = pd.DataFrame(
        [
            {
                "id_objeto": 1,
                "nome": "3548 Eurybates",
                "ra": "13h34m24.23s",
                "dec": "-08d19m34.99s",
                "tipo": "Asteroide",
                "magnitude": 16.8,
                "observatorios_observados": "Não informado",
                "link_fonte": "",
                "tempo_total_obs_h": 0.0,
            },
            {
                "id_objeto": 2,
                "nome": "623 Chimaera",
                "ra": "11h41m35.38s",
                "dec": "-04d35m07.01s",
                "tipo": "Asteroide",
                "magnitude": 14.2,
                "observatorios_observados": "Não informado",
                "link_fonte": "",
                "tempo_total_obs_h": 0.0,
            },
            {
                "id_objeto": 3,
                "nome": "13294 Rockox",
                "ra": "07h01m11.42s",
                "dec": "+26d44m21.22s",
                "tipo": "Asteroide",
                "magnitude": 17.4,
                "observatorios_observados": "Não informado",
                "link_fonte": "",
                "tempo_total_obs_h": 0.0,
            },
        ],
        columns=OBJ_COLS,
    )
    observatorios = pd.DataFrame(
        [
            {
                "nome": "Observatório do Pico dos Dias (OPD)",
                "latitude": -22.5344,
                "longitude": -45.5825,
                "altitude_m": 1864.0,
                "telescopios": "Boller & Chivens 0.6m (F/6.7), Perkin-Elmer 1.6m, Zeiss 0.6m",
                "link_fonte": "https://www.gov.br/lna/pt-br/composicao-1/opd",
            },
            {
                "nome": "Goytacazes",
                "latitude": -21.7545,
                "longitude": -41.3244,
                "altitude_m": 14.0,
                "telescopios": "Telescópio Goytacazes",
                "link_fonte": "",
            },
            {
                "nome": "OASI",
                "latitude": -8.7272,
                "longitude": -38.6833,
                "altitude_m": 292.0,
                "telescopios": "Telescópio 1.0m",
                "link_fonte": "",
            },
        ],
        columns=SITE_COLS,
    )
    observacoes = pd.DataFrame(columns=OBS_COLS)
    return objetos, observatorios, observacoes


def clean_observacoes(df: pd.DataFrame) -> pd.DataFrame:
    """Remove colunas auxiliares U/V/W (Resumo das Observações / Unnamed: 18..22) e trata NaNs."""
    df = df.copy()
    cols_to_drop = [
        c
        for c in df.columns
        if str(c).strip().lower().startswith("unnamed:")
        or "resumo" in str(c).strip().lower()
    ]
    if cols_to_drop:
        df = df.drop(columns=cols_to_drop, errors="ignore")

    # Garante todas as colunas esperadas
    for col in OBS_COLS:
        if col not in df.columns:
            df[col] = np.nan

    df = df[OBS_COLS]
    df = df.dropna(how="all")

    numeric_cols = ["tempo_exposicao_s", "tempo_observado_h", "dia", "mes", "ano"]
    for col in numeric_cols:
        df[col] = pd.to_numeric(df[col], errors="coerce")

    text_cols = [c for c in OBS_COLS if c not in numeric_cols and c != "id_obs"]
    for col in text_cols:
        df[col] = (
            df[col]
            .fillna("Não informado")
            .astype(str)
            .str.strip()
            .replace({"": "Não informado", "nan": "Não informado", "None": "Não informado"})
        )

    if "data_obs" in df.columns:
        parsed_dates = pd.to_datetime(df["data_obs"], errors="coerce", dayfirst=True)
        df["ano"] = df["ano"].fillna(parsed_dates.dt.year)
        df["mes"] = df["mes"].fillna(parsed_dates.dt.month)
        df["dia"] = df["dia"].fillna(parsed_dates.dt.day)

    return df.reset_index(drop=True)


def clean_objetos(df: pd.DataFrame) -> pd.DataFrame:
    df = df.copy()
    cols_to_drop = [c for c in df.columns if str(c).strip().lower().startswith("unnamed:")]
    if cols_to_drop:
        df = df.drop(columns=cols_to_drop, errors="ignore")
    for col in OBJ_COLS:
        if col not in df.columns:
            df[col] = np.nan
    df = df[OBJ_COLS].dropna(subset=["nome"], how="all")
    df["magnitude"] = pd.to_numeric(df["magnitude"], errors="coerce")
    df["tempo_total_obs_h"] = pd.to_numeric(df["tempo_total_obs_h"], errors="coerce").fillna(0.0)
    for col in ["nome", "ra", "dec", "tipo", "observatorios_observados"]:
        df[col] = (
            df[col]
            .fillna("Não informado")
            .astype(str)
            .str.strip()
            .replace({"": "Não informado", "nan": "Não informado"})
        )
    df["link_fonte"] = df["link_fonte"].fillna("").astype(str).str.strip()
    return df.reset_index(drop=True)


def clean_observatorios(df: pd.DataFrame) -> pd.DataFrame:
    df = df.copy()
    cols_to_drop = [c for c in df.columns if str(c).strip().lower().startswith("unnamed:")]
    if cols_to_drop:
        df = df.drop(columns=cols_to_drop, errors="ignore")
    for col in SITE_COLS:
        if col not in df.columns:
            df[col] = np.nan
    df = df[SITE_COLS].dropna(subset=["nome"], how="all")
    for col in ["latitude", "longitude", "altitude_m"]:
        df[col] = pd.to_numeric(df[col], errors="coerce")
    df["altitude_m"] = df["altitude_m"].fillna(0.0)
    df["telescopios"] = df["telescopios"].fillna("Não informado").astype(str).str.strip()
    df["link_fonte"] = df["link_fonte"].fillna("").astype(str).str.strip()
    return df.dropna(subset=["latitude", "longitude"]).reset_index(drop=True)


@st.cache_data(ttl=120, show_spinner=False)
def load_data() -> Tuple[pd.DataFrame, pd.DataFrame, pd.DataFrame, str]:
    """Carrega dados do Google Sheets (quando ativado), Excel local ou seed inicial."""
    if USE_GSHEETS:
        # Exemplo de migração com st-gsheets-connection:
        # from streamlit_gsheets import GSheetsConnection
        # conn = st.connection("gsheets", type=GSheetsConnection)
        # obj = conn.read(worksheet="objetos", ttl=60)
        # obs_sites = conn.read(worksheet="observatorios", ttl=60)
        # logs = conn.read(worksheet="observacoes", ttl=60)
        # return clean_objetos(obj), clean_observatorios(obs_sites), clean_observacoes(logs), "Google Sheets"
        try:
            from streamlit_gsheets import GSheetsConnection  # type: ignore

            conn = st.connection("gsheets", type=GSheetsConnection)
            obj = conn.read(worksheet="objetos", ttl=60)
            sites = conn.read(worksheet="observatorios", ttl=60)
            logs = conn.read(worksheet="observacoes", ttl=60)
            return clean_objetos(obj), clean_observatorios(sites), clean_observacoes(logs), "Google Sheets"
        except Exception as exc:
            st.warning(f"Falha ao conectar ao Google Sheets ({exc}). Usando fallback local.")

    if EXCEL_PATH.exists():
        try:
            xls = pd.ExcelFile(EXCEL_PATH, engine="openpyxl")
            obj = pd.read_excel(xls, sheet_name="objetos") if "objetos" in xls.sheet_names else pd.DataFrame(columns=OBJ_COLS)
            sites = pd.read_excel(xls, sheet_name="observatorios") if "observatorios" in xls.sheet_names else pd.DataFrame(columns=SITE_COLS)
            logs = pd.read_excel(xls, sheet_name="observacoes") if "observacoes" in xls.sheet_names else pd.DataFrame(columns=OBS_COLS)
            return clean_objetos(obj), clean_observatorios(sites), clean_observacoes(logs), f"Excel ({EXCEL_PATH.name})"
        except Exception as exc:
            st.error(f"Erro ao ler `{EXCEL_PATH.name}`: {exc}")

    obj, sites, logs = _seed_defaults()
    return obj, sites, logs, "Exemplos Iniciais (envie Observacoes_Astro.xlsx na pasta do app)"


def save_to_excel(objetos: pd.DataFrame, observatorios: pd.DataFrame, observacoes: pd.DataFrame) -> None:
    """Persiste as 3 abas no arquivo local Observacoes_Astro.xlsx (para deploy em nuvem, prefira Google Sheets)."""
    with pd.ExcelWriter(EXCEL_PATH, engine="openpyxl") as writer:
        objetos.to_excel(writer, sheet_name="objetos", index=False)
        observatorios.to_excel(writer, sheet_name="observatorios", index=False)
        observacoes.to_excel(writer, sheet_name="observacoes", index=False)
    load_data.clear()


# ==============================================================================
# MOTOR ASTRONÔMICO (ASTROPY + ASTROPLAN)
# ==============================================================================
def parse_skycoord_safe(ra_str: str, dec_str: str) -> Tuple[Optional[SkyCoord], Optional[str]]:
    """Converte RA/Dec em SkyCoord aceitando formatos sexagesimais (hms/dms) ou graus decimais."""
    ra_clean = str(ra_str).strip()
    dec_clean = str(dec_str).strip()
    if not ra_clean or not dec_clean or ra_clean == "Não informado" or dec_clean == "Não informado":
        return None, "Coordenadas RA/Dec ausentes ou marcadas como 'Não informado'."

    # Tenta primeiro formato hms/dms (ex: 13h34m24.23s, -08d19m34.99s)
    for unit_pair in [(u.hourangle, u.deg), (u.deg, u.deg)]:
        try:
            coord = SkyCoord(ra_clean, dec_clean, unit=unit_pair, frame="icrs")
            return coord, None
        except Exception:
            continue

    return None, f"Não foi possível interpretar RA='{ra_clean}' e Dec='{dec_clean}'. Use ex: 13h34m24.23s e -08d19m34.99s."


def build_observer(site_row: pd.Series) -> Observer:
    location = EarthLocation(
        lat=float(site_row["latitude"]) * u.deg,
        lon=float(site_row["longitude"]) * u.deg,
        height=float(site_row.get("altitude_m", 0.0) or 0.0) * u.m,
    )
    return Observer(location=location, name=str(site_row["nome"]), timezone="UTC")


def compute_night_curve(
    coord: SkyCoord,
    observer: Observer,
    night_date: dt.date,
    n_points: int = 85,
) -> Dict[str, np.ndarray]:
    """Calcula elevação, airmass e altura do Sol durante a janela noturna local (~17h–07h)."""
    lon_deg = observer.location.lon.deg
    tz_offset_h = round(lon_deg / 15.0)
    start_utc = dt.datetime.combine(night_date, dt.time(17, 0)) - dt.timedelta(hours=tz_offset_h)
    hours_offset = np.linspace(0.0, 14.0, n_points)
    times = Time(start_utc) + hours_offset * u.hour

    altaz_frame = AltAz(obstime=times, location=observer.location)
    target_altaz = coord.transform_to(altaz_frame)
    sun_altaz = get_sun(times).transform_to(altaz_frame)

    alt_deg = target_altaz.alt.deg
    sun_alt_deg = sun_altaz.alt.deg
    is_astro_night = sun_alt_deg <= -18.0
    airmass = np.where(alt_deg > 1.0, target_altaz.secz.value, np.nan)
    airmass = np.where((airmass >= 1.0) & (airmass <= 10.0), airmass, np.nan)

    local_hours = (17.0 + hours_offset) % 24.0
    return {
        "times": times,
        "hours_offset": hours_offset,
        "local_hours": local_hours,
        "alt_deg": alt_deg,
        "sun_alt_deg": sun_alt_deg,
        "is_astro_night": is_astro_night,
        "airmass": airmass,
    }


def evaluate_visibility_period(
    coord: SkyCoord,
    observer: Observer,
    start_date: dt.date,
    end_date: dt.date,
    min_elev_deg: float,
    max_days: int = 31,
) -> Dict[str, object]:
    """Avalia quantas noites astronômicas no intervalo têm o alvo acima da elevação mínima."""
    total_span = (end_date - start_date).days + 1
    dates = [start_date + dt.timedelta(days=i) for i in range(min(max(total_span, 1), max_days))]

    suitable_dates: List[str] = []
    best_max_alt = -90.0
    best_date = dates[0]
    best_airmass = np.nan
    best_curve: Dict[str, np.ndarray] = {}

    for d in dates:
        curve = compute_night_curve(coord, observer, d, n_points=57)
        mask_night = curve["is_astro_night"]
        night_alts = curve["alt_deg"][mask_night]
        if len(night_alts) == 0:
            continue
        night_max = float(np.nanmax(night_alts))
        if np.any(night_alts >= min_elev_deg):
            suitable_dates.append(d.strftime("%d/%m/%Y"))
        if night_max > best_max_alt or not best_curve:
            best_max_alt = night_max
            best_date = d
            best_curve = curve
            night_ams = curve["airmass"][mask_night]
            best_airmass = float(np.nanmin(night_ams)) if np.any(np.isfinite(night_ams)) else np.nan

    if suitable_dates and best_max_alt >= min_elev_deg + 5.0:
        status = "✅ Visível"
    elif suitable_dates:
        status = "⚠️ Parcial"
    else:
        status = "❌ Não visível"

    return {
        "status": status,
        "noites_aptas": len(suitable_dates),
        "noites_avaliadas": len(dates),
        "alt_max_deg": round(best_max_alt, 1),
        "airmass_min": None if np.isnan(best_airmass) else round(best_airmass, 2),
        "melhor_noite": best_date,
        "amostra_noites": ", ".join(suitable_dates[:5]) if suitable_dates else "—",
        "curve": best_curve,
    }


def plot_elevation_airmass(curve: Dict[str, np.ndarray], target_name: str, site_name: str, min_elev: float, night_date: dt.date):
    fig, ax1 = plt.subplots(figsize=(9.5, 4.2), dpi=120)
    fig.patch.set_facecolor("#0E1629")
    ax1.set_facecolor("#0E1629")

    x = curve["hours_offset"]
    alt = curve["alt_deg"]
    am = curve["airmass"]
    is_night = curve["is_astro_night"]

    # Sombreamento da noite astronômica (Sol <= -18°)
    if np.any(is_night):
        ax1.fill_between(x, 0, 90, where=is_night, color="#050812", alpha=0.78, label="Noite astronômica (Sol < -18°)")

    ax1.plot(x, alt, color="#38BDF8", linewidth=2.4, label="Elevação (°)")
    ax1.axhline(min_elev, color="#34D399", linestyle="--", linewidth=1.4, label=f"Elevação mínima ({min_elev:.0f}°)")

    ax1.set_ylim(0, 90)
    ax1.set_xlim(0, 14)
    ax1.set_ylabel("Elevação (°)", color="#38BDF8")
    ax1.tick_params(axis="y", colors="#CBD5E1")
    ax1.tick_params(axis="x", colors="#CBD5E1")
    ax1.grid(color="#283556", alpha=0.45, linewidth=0.8)

    xticks = np.linspace(0, 14, 8)
    xlabels = [f"{int((17 + t) % 24):02d}:00" for t in xticks]
    ax1.set_xticks(xticks)
    ax1.set_xticklabels(xlabels)
    ax1.set_xlabel("Hora solar local", color="#CBD5E1")

    ax2 = ax1.twinx()
    ax2.plot(x, am, color="#F59E0B", linestyle=":", linewidth=2.0, label="Airmass")
    ax2.set_ylim(1.0, 4.0)
    ax2.invert_yaxis()
    ax2.set_ylabel("Airmass", color="#F59E0B")
    ax2.tick_params(axis="y", colors="#F59E0B")

    ax1.set_title(f"{target_name} — {site_name} ({night_date.strftime('%d/%m/%Y')})", color="#F1F5F9", fontsize=12, pad=10)

    lines_1, labels_1 = ax1.get_legend_handles_labels()
    lines_2, labels_2 = ax2.get_legend_handles_labels()
    ax1.legend(lines_1 + lines_2, labels_1 + labels_2, loc="upper right", facecolor="#17213A", edgecolor="#283556", labelcolor="#F1F5F9", fontsize=8)

    fig.tight_layout()
    return fig


# ==============================================================================
# INTERFACE PRINCIPAL (4 ABAS)
# ==============================================================================
objetos_df, observatorios_df, observacoes_df, fonte_dados = load_data()

st.title("🔭 AstroPlan — Observações Astronômicas & Visibilidade")
st.caption(f"Fonte ativa: **{fonte_dados}** • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.")

tab1, tab2, tab3, tab4 = st.tabs(
    [
        "📊 Painel & Resumo",
        "📚 Catálogo & Histórico",
        "🌌 Planejador de Visibilidade",
        "➕ Novos Cadastros",
    ]
)

# ------------------------------------------------------------------------------
# ABA 1: PAINEL & RESUMO
# ------------------------------------------------------------------------------
with tab1:
    total_obs = len(observacoes_df)
    objetos_unicos = observacoes_df["objeto"].nunique() if total_obs > 0 else len(objetos_df)
    total_sites = len(observatorios_df)
    horas_totais = float(observacoes_df["tempo_observado_h"].sum()) if total_obs > 0 else float(objetos_df["tempo_total_obs_h"].sum())
    segundos_totais = float(observacoes_df["tempo_exposicao_s"].sum()) if total_obs > 0 else 0.0

    c1, c2, c3, c4 = st.columns(4)
    c1.metric("Total de Observações", f"{total_obs}")
    c2.metric("Objetos Únicos", f"{objetos_unicos}", f"{len(objetos_df)} no catálogo")
    c3.metric("Observatórios", f"{total_sites}")
    c4.metric("Tempo Total Observado", f"{horas_totais:.2f} h", f"{segundos_totais:,.0f} s de exposição")

    st.divider()
    if total_obs == 0:
        st.info(
            "Nenhuma observação encontrada na aba `observacoes`. "
            "Coloque o arquivo `Observacoes_Astro.xlsx` na mesma pasta do `app.py` "
            "ou cadastre novas sessões na aba **Novos Cadastros**."
        )
    else:
        col_g1, col_g2 = st.columns(2)
        with col_g1:
            st.subheader("Top 10 Objetos Mais Observados")
            top_obj = observacoes_df["objeto"].value_counts().head(10).reset_index()
            top_obj.columns = ["Objeto", "Observações"]
            fig_top = px.bar(top_obj, x="Observações", y="Objeto", orientation="h", color_discrete_sequence=["#38BDF8"])
            fig_top.update_layout(yaxis={"categoryorder": "total ascending"}, margin=dict(l=10, r=10, t=20, b=10))
            st.plotly_chart(fig_top, use_container_width=True)

        with col_g2:
            st.subheader("Distribuição por Observatório")
            by_site = observacoes_df["observatorio"].value_counts().reset_index()
            by_site.columns = ["Observatório", "Observações"]
            fig_site = px.pie(by_site, values="Observações", names="Observatório", hole=0.45)
            fig_site.update_layout(margin=dict(l=10, r=10, t=20, b=10))
            st.plotly_chart(fig_site, use_container_width=True)

        st.subheader("Observações por Ano")
        by_year = observacoes_df.dropna(subset=["ano"]).copy()
        if not by_year.empty:
            by_year["ano"] = by_year["ano"].astype(int)
            year_counts = by_year["ano"].value_counts().sort_index().reset_index()
            year_counts.columns = ["Ano", "Observações"]
            fig_year = px.bar(year_counts, x="Ano", y="Observações", color_discrete_sequence=["#F59E0B"])
            st.plotly_chart(fig_year, use_container_width=True)

# ------------------------------------------------------------------------------
# ABA 2: CATÁLOGO & HISTÓRICO DE OBSERVAÇÕES
# ------------------------------------------------------------------------------
with tab2:
    st.subheader("Catálogo de Objetos")
    busca_obj = st.text_input("Buscar objeto por nome, tipo ou coordenadas:", key="busca_obj")
    obj_view = objetos_df.copy()
    if busca_obj.strip():
        mask = obj_view.apply(lambda r: busca_obj.lower() in " ".join(r.astype(str)).lower(), axis=1)
        obj_view = obj_view[mask]
    st.dataframe(obj_view, use_container_width=True, hide_index=True)

    st.divider()
    st.subheader("Histórico de Observações")
    if observacoes_df.empty:
        st.caption("Sem sessões registradas até o momento.")
    else:
        f1, f2, f3, f4, f5 = st.columns(5)
        with f1:
            sel_obj = st.multiselect("Objeto", sorted(observacoes_df["objeto"].unique()))
        with f2:
            sel_site = st.multiselect("Observatório", sorted(observacoes_df["observatorio"].unique()))
        with f3:
            sel_tel = st.multiselect("Telescópio", sorted(observacoes_df["telescopio"].unique()))
        with f4:
            anos_disp = sorted([int(a) for a in observacoes_df["ano"].dropna().unique()])
            sel_ano = st.multiselect("Ano", anos_disp)
        with f5:
            projs = sorted(set(observacoes_df["projeto"].unique()) | set(observacoes_df["observador"].unique()))
            sel_proj_obs = st.multiselect("Projeto / Observador", projs)

        df_f = observacoes_df.copy()
        if sel_obj:
            df_f = df_f[df_f["objeto"].isin(sel_obj)]
        if sel_site:
            df_f = df_f[df_f["observatorio"].isin(sel_site)]
        if sel_tel:
            df_f = df_f[df_f["telescopio"].isin(sel_tel)]
        if sel_ano:
            df_f = df_f[df_f["ano"].isin(sel_ano)]
        if sel_proj_obs:
            df_f = df_f[df_f["projeto"].isin(sel_proj_obs) | df_f["observador"].isin(sel_proj_obs)]

        st.write(f"Exibindo **{len(df_f)}** de **{len(observacoes_df)}** observações.")
        st.dataframe(df_f, use_container_width=True, hide_index=True)

# ------------------------------------------------------------------------------
# ABA 3: PLANEJADOR DE VISIBILIDADE
# ------------------------------------------------------------------------------
with tab3:
    modo = st.radio(
        "Modo de Pesquisa:",
        ["Pesquisar por Objeto", "Pesquisar por Observatório"],
        horizontal=True,
    )

    p1, p2, p3 = st.columns(3)
    with p1:
        data_ini = st.date_input("Data inicial", value=dt.date.today())
    with p2:
        data_fim = st.date_input("Data final", value=dt.date.today() + dt.timedelta(days=14))
    with p3:
        elev_min = st.slider("Elevação mínima (°)", min_value=10, max_value=70, value=30, step=5)

    if data_fim < data_ini:
        st.error("A data final deve ser igual ou posterior à data inicial.")
    elif modo == "Pesquisar por Objeto":
        usar_manual = st.checkbox("Digitar RA/Dec manualmente")
        if usar_manual:
            mc1, mc2, mc3 = st.columns(3)
            alvo_nome = mc1.text_input("Nome do alvo", value="Alvo Manual")
            alvo_ra = mc2.text_input("RA (ex: 13h34m24.23s)", value="13h34m24.23s")
            alvo_dec = mc3.text_input("Dec (ex: -08d19m34.99s)", value="-08d19m34.99s")
        else:
            nomes_obj = objetos_df["nome"].tolist()
            if not nomes_obj:
                st.warning("Cadastre ao menos um objeto primeiro.")
                alvo_nome, alvo_ra, alvo_dec = "", "", ""
            else:
                alvo_nome = st.selectbox("Selecione o Objeto do Catálogo", nomes_obj)
                row_obj = objetos_df[objetos_df["nome"] == alvo_nome].iloc[0]
                alvo_ra, alvo_dec = row_obj["ra"], row_obj["dec"]
                st.caption(f"Coordenadas: **RA `{alvo_ra}`** • **Dec `{alvo_dec}`** • Mag `{row_obj['magnitude']}`")

        if st.button("Calcular Visibilidade nos Observatórios", type="primary"):
            coord, err = parse_skycoord_safe(alvo_ra, alvo_dec)
            if err or coord is None:
                st.error(err)
            else:
                resultados = []
                curvas = {}
                with st.spinner("Calculando efemérides com astropy/astroplan..."):
                    for _, site_row in observatorios_df.iterrows():
                        obs = build_observer(site_row)
                        res = evaluate_visibility_period(coord, obs, data_ini, data_fim, float(elev_min))
                        resultados.append(
                            {
                                "Observatório": site_row["nome"],
                                "Status": res["status"],
                                "Noites Aptas": f"{res['noites_aptas']}/{res['noites_avaliadas']}",
                                "Alt. Máx (°)": res["alt_max_deg"],
                                "Airmass Mín.": res["airmass_min"],
                                "Telescópios": site_row["telescopios"],
                                "Amostra de Noites Aptas": res["amostra_noites"],
                            }
                        )
                        curvas[site_row["nome"]] = (res["curve"], res["melhor_noite"])

                st.session_state["vis_obj_res"] = pd.DataFrame(resultados)
                st.session_state["vis_obj_curves"] = curvas
                st.session_state["vis_obj_name"] = alvo_nome
                st.session_state["vis_obj_elev"] = float(elev_min)

        if "vis_obj_res" in st.session_state:
            st.dataframe(st.session_state["vis_obj_res"], use_container_width=True, hide_index=True)
            curvas = st.session_state["vis_obj_curves"]
            obs_grafico = st.selectbox("Observatório para o gráfico Elevação / Airmass:", list(curvas.keys()))
            curve_data, best_night = curvas[obs_grafico]
            if curve_data:
                fig = plot_elevation_airmass(
                    curve_data,
                    st.session_state["vis_obj_name"],
                    obs_grafico,
                    st.session_state["vis_obj_elev"],
                    best_night,
                )
                st.pyplot(fig, clear_figure=True)

    else:
        if observatorios_df.empty:
            st.warning("Cadastre ao menos um observatório.")
        else:
            site_escolhido = st.selectbox("Selecione o Observatório", observatorios_df["nome"].tolist())
            site_row = observatorios_df[observatorios_df["nome"] == site_escolhido].iloc[0]
            if st.button("Listar Objetos Visíveis", type="primary"):
                obs = build_observer(site_row)
                linhas = []
                curvas_site = {}
                with st.spinner("Avaliando catálogo..."):
                    for _, o_row in objetos_df.iterrows():
                        coord, err = parse_skycoord_safe(o_row["ra"], o_row["dec"])
                        if err or coord is None:
                            linhas.append(
                                {
                                    "Objeto": o_row["nome"],
                                    "Status": "⚠️ Erro coord.",
                                    "RA": o_row["ra"],
                                    "Dec": o_row["dec"],
                                    "Noites Aptas": "0/0",
                                    "Alt. Máx (°)": None,
                                    "Airmass Mín.": None,
                                    "Detalhe": err,
                                }
                            )
                            continue
                        res = evaluate_visibility_period(coord, obs, data_ini, data_fim, float(elev_min))
                        linhas.append(
                            {
                                "Objeto": o_row["nome"],
                                "Status": res["status"],
                                "RA": o_row["ra"],
                                "Dec": o_row["dec"],
                                "Noites Aptas": f"{res['noites_aptas']}/{res['noites_avaliadas']}",
                                "Alt. Máx (°)": res["alt_max_deg"],
                                "Airmass Mín.": res["airmass_min"],
                                "Detalhe": res["amostra_noites"],
                            }
                        )
                        curvas_site[o_row["nome"]] = (res["curve"], res["melhor_noite"])

                st.session_state["vis_site_res"] = pd.DataFrame(linhas)
                st.session_state["vis_site_curves"] = curvas_site
                st.session_state["vis_site_name"] = site_escolhido
                st.session_state["vis_site_elev"] = float(elev_min)

            if "vis_site_res" in st.session_state:
                st.dataframe(st.session_state["vis_site_res"], use_container_width=True, hide_index=True)
                curvas_site = st.session_state["vis_site_curves"]
                if curvas_site:
                    obj_plot = st.selectbox("Objeto para visualizar Elevação / Airmass:", list(curvas_site.keys()))
                    curve_data, best_night = curvas_site[obj_plot]
                    if curve_data:
                        fig = plot_elevation_airmass(
                            curve_data,
                            obj_plot,
                            st.session_state["vis_site_name"],
                            st.session_state["vis_site_elev"],
                            best_night,
                        )
                        st.pyplot(fig, clear_figure=True)

# ------------------------------------------------------------------------------
# ABA 4: NOVOS CADASTROS
# ------------------------------------------------------------------------------
with tab4:
    st.info(
        "Os formulários abaixo salvam localmente em `Observacoes_Astro.xlsx`. "
        "No Streamlit Community Cloud, o disco é efêmero — ative `USE_GSHEETS = True` "
        "com `st-gsheets-connection` para persistência em nuvem."
    )

    f_tab1, f_tab2, f_tab3 = st.tabs(["Nova Observação", "Novo Objeto", "Novo Observatório"])

    with f_tab1:
        with st.form("form_observacao"):
            o1, o2, o3 = st.columns(3)
            f_obj = o1.selectbox("Objeto", objetos_df["nome"].tolist() if not objetos_df.empty else [""])
            f_data = o2.date_input("Data da observação", value=dt.date.today())
            f_site = o3.selectbox("Observatório", observatorios_df["nome"].tolist() if not observatorios_df.empty else [""])

            o4, o5, o6 = st.columns(3)
            f_tel = o4.text_input("Telescópio")
            f_inst = o5.text_input("Instrumento")
            f_filt = o6.text_input("Filtros")

            o7, o8, o9 = st.columns(3)
            f_exp = o7.number_input("Tempo de exposição (s)", min_value=0.0, value=0.0, step=10.0)
            f_horas = o8.number_input("Tempo total observado (h)", min_value=0.0, value=0.0, step=0.25)
            f_obs_user = o9.text_input("Observador")

            f_proj = st.text_input("Projeto")
            f_notas = st.text_area("Notas")
            submitted = st.form_submit_button("Salvar Observação", type="primary")
            if submitted:
                novo_id = int(len(observacoes_df) + 1)
                nova_linha = pd.DataFrame(
                    [
                        {
                            "id_obs": novo_id,
                            "objeto": f_obj or "Não informado",
                            "data_obs": f_data.strftime("%Y-%m-%d"),
                            "observatorio": f_site or "Não informado",
                            "telescopio": f_tel.strip() or "Não informado",
                            "instrumento": f_inst.strip() or "Não informado",
                            "filtros": f_filt.strip() or "Não informado",
                            "tempo_exposicao_s": f_exp,
                            "observador": f_obs_user.strip() or "Não informado",
                            "notas": f_notas.strip() or "Não informado",
                            "dia": f_data.day,
                            "mes": f_data.month,
                            "ano": f_data.year,
                            "projeto": f_proj.strip() or "Não informado",
                            "link_observatorio": "",
                            "link_fonte": "",
                            "periodo_observado": str(f_data.year),
                            "tempo_observado_h": f_horas if f_horas > 0 else (f_exp / 3600.0),
                        }
                    ]
                )
                observacoes_atual = pd.concat([observacoes_df, nova_linha], ignore_index=True)
                save_to_excel(objetos_df, observatorios_df, observacoes_atual)
                st.success("Observação salva com sucesso!")
                st.rerun()

    with f_tab2:
        with st.form("form_objeto"):
            n_nome = st.text_input("Nome do objeto (ex: 3548 Eurybates)")
            c_ra, c_dec = st.columns(2)
            n_ra = c_ra.text_input("RA (ex: 13h34m24.23s)")
            n_dec = c_dec.text_input("Dec (ex: -08d19m34.99s)")
            c_t, c_m = st.columns(2)
            n_tipo = c_t.text_input("Tipo", value="Asteroide")
            n_mag = c_m.number_input("Magnitude", value=15.0, step=0.1)
            n_link = st.text_input("Link / Fonte")
            if st.form_submit_button("Salvar Objeto", type="primary"):
                coord, err = parse_skycoord_safe(n_ra, n_dec)
                if not n_nome.strip():
                    st.error("Informe o nome do objeto.")
                elif err or coord is None:
                    st.error(err)
                else:
                    nova_linha = pd.DataFrame(
                        [
                            {
                                "id_objeto": int(len(objetos_df) + 1),
                                "nome": n_nome.strip(),
                                "ra": n_ra.strip(),
                                "dec": n_dec.strip(),
                                "tipo": n_tipo.strip() or "Não informado",
                                "magnitude": n_mag,
                                "observatorios_observados": "Não informado",
                                "link_fonte": n_link.strip(),
                                "tempo_total_obs_h": 0.0,
                            }
                        ]
                    )
                    save_to_excel(pd.concat([objetos_df, nova_linha], ignore_index=True), observatorios_df, observacoes_df)
                    st.success(f"Objeto '{n_nome}' salvo!")
                    st.rerun()

    with f_tab3:
        with st.form("form_observatorio"):
            s_nome = st.text_input("Nome do observatório")
            s1, s2, s3 = st.columns(3)
            s_lat = s1.number_input("Latitude (°)", min_value=-90.0, max_value=90.0, value=-22.5344, format="%.4f")
            s_lon = s2.number_input("Longitude (°)", min_value=-180.0, max_value=180.0, value=-45.5825, format="%.4f")
            s_alt = s3.number_input("Altitude (m)", value=1000.0, step=10.0)
            s_tel = st.text_input("Telescópios disponíveis")
            s_link = st.text_input("Link / Fonte")
            if st.form_submit_button("Salvar Observatório", type="primary"):
                if not s_nome.strip():
                    st.error("Informe o nome do observatório.")
                else:
                    nova_linha = pd.DataFrame(
                        [
                            {
                                "nome": s_nome.strip(),
                                "latitude": s_lat,
                                "longitude": s_lon,
                                "altitude_m": s_alt,
                                "telescopios": s_tel.strip() or "Não informado",
                                "link_fonte": s_link.strip(),
                            }
                        ]
                    )
                    save_to_excel(objetos_df, pd.concat([observatorios_df, nova_linha], ignore_index=True), observacoes_df)
                    st.success(f"Observatório '{s_nome}' salvo!")
                    st.rerun()
