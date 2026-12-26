"""
Planejador e Organizador de Observações Astronômicas (Streamlit + Astropy + Astroplan)
======================================================================================
Lê dados de `Observacoes_Astro.xlsx` (3 abas: objetos, observatorios, observacoes)
com estrutura preparada para migração direta ao Google Sheets via `st-gsheets-connection`.
"""

from __future__ import annotations

import base64
import datetime as dt
import io
import json
import os
import re
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Dict, List, Optional, Tuple
from urllib.parse import quote

import astropy.units as u
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
import plotly.express as px
import requests
import streamlit as st
from astroplan import FixedTarget, Observer
from astropy.coordinates import AltAz, EarthLocation, SkyCoord, get_sun
from astropy.time import Time
from orion_i18n import (
    GROUP_FULL_TITLE,
    I18N,
    LANG_OPTIONS,
    NICOLI_LATTES_URL,
    ORION_PUBLICATIONS,
    ORION_RESEARCHERS,
    ORION_SITE_URL,
    ORION_STUDENTS,
)

# ==============================================================================
# CONFIGURAÇÕES GERAIS E AUTORIA
# ==============================================================================
st.set_page_config(
    page_title="AstroPlan — ORION • Nicoli Rocha",
    page_icon="🔭",
    layout="wide",
    initial_sidebar_state="collapsed",
)

AUTHOR_NAME = "Nicoli Rocha"
AUTHOR_EMAIL = "nicoli.rocha@unesp.br"
ADMIN_EMAIL = "nicoli.rocha@unesp.br"

ASSETS_DIR = Path(__file__).parent / "assets"
LOGO_ORION_PATH = ASSETS_DIR / "logo_orion.png"
LOGO_NR_PATH = ASSETS_DIR / "logo_nr.png"
ALLSKY_GLOBE_PATH = ASSETS_DIR / "allsky_globe.jpg"
GROUP_ARTICLES_PATH = Path("group_articles.json")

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
    nightly_rows: List[Dict[str, object]] = []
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
        night_max_idx = int(np.nanargmax(night_alts))
        night_max = float(night_alts[night_max_idx])
        night_ams = curve["airmass"][mask_night]
        night_min_am = float(np.nanmin(night_ams)) if np.any(np.isfinite(night_ams)) else None
        night_peak_h = float(curve["local_hours"][mask_night][night_max_idx])
        is_suitable = bool(np.any(night_alts >= min_elev_deg))
        if is_suitable:
            suitable_dates.append(d.strftime("%d/%m/%Y"))
        n_status = "✅ Visível" if is_suitable and night_max >= min_elev_deg + 5.0 else ("⚠️ Parcial" if is_suitable else "❌ Não visível")
        nightly_rows.append(
            {
                "Datas": d.strftime("%d/%m/%Y"),
                "Elevação (°)": round(night_max, 2),
                "Airmass": None if night_min_am is None else round(night_min_am, 2),
                "Horário Pico (Local)": f"{int(night_peak_h):02d}:{int((night_peak_h % 1) * 60):02d}",
                "Status": n_status,
            }
        )
        if night_max > best_max_alt or not best_curve:
            best_max_alt = night_max
            best_date = d
            best_curve = curve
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
        "nightly_rows": nightly_rows,
        "curve": best_curve,
    }


# ==============================================================================
# INTEGRAÇÃO NASA/JPL (SBDB LOOKUP + HORIZONS) E EXPORTAÇÃO EXCEL (.XLSX)
# ==============================================================================
@st.cache_data(ttl=600, show_spinner=False)
def query_jpl_sbdb(search_term: str) -> Tuple[Optional[Dict[str, object]], Optional[str]]:
    """Consulta o Small-Body Database Lookup API da NASA/JPL (sem necessidade de chave)."""
    term = search_term.strip()
    if not term:
        return None, "Digite o nome ou número do corpo (ex: 3548 Eurybates ou 433 Eros)."
    url = f"https://ssd-api.jpl.nasa.gov/sbdb.api?sstr={quote(term)}&phys-par=1"
    try:
        resp = requests.get(url, timeout=15)
        if resp.status_code != 200:
            return None, f"Erro na API SBDB (HTTP {resp.status_code})."
        data = resp.json()
        if "object" not in data:
            return None, data.get("message", f"Objeto '{term}' não encontrado no SBDB.")
        obj = data["object"]
        des = obj.get("des", term)
        phys_map = {item.get("name"): item.get("value") for item in data.get("phys_par", []) if isinstance(item, dict)}
        elem_map = {
            el.get("name"): el.get("value")
            for el in data.get("orbit", {}).get("elements", [])
            if isinstance(el, dict)
        }
        return {
            "des": des,
            "fullname": obj.get("fullname", des),
            "orbit_class": (obj.get("orbit_class") or {}).get("name", obj.get("kind", "Pequeno Corpo")),
            "H": pd.to_numeric(phys_map.get("H"), errors="coerce"),
            "diameter_km": pd.to_numeric(phys_map.get("diameter"), errors="coerce"),
            "albedo": pd.to_numeric(phys_map.get("albedo"), errors="coerce"),
            "a_au": pd.to_numeric(elem_map.get("a"), errors="coerce"),
            "e": pd.to_numeric(elem_map.get("e"), errors="coerce"),
            "i_deg": pd.to_numeric(elem_map.get("i"), errors="coerce"),
            "sbdb_url": f"https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/?sstr={quote(str(des))}",
        }, None
    except Exception as exc:
        return None, f"Falha ao consultar JPL SBDB: {exc}"


@st.cache_data(ttl=300, show_spinner=False)
def query_jpl_horizons(
    command: str,
    lat_deg: float,
    lon_deg: float,
    alt_m: float,
    start_date: dt.date,
    stop_date: dt.date,
    step_size: str = "1d",
) -> Tuple[Optional[pd.DataFrame], Optional[str]]:
    """Puxa efemérides topocêntricas reais (RA, Dec, Az, Elevação, APmag) do JPL Horizons."""
    alt_km = float(alt_m) / 1000.0
    site_coord = f"{lon_deg:.5f},{lat_deg:.5f},{alt_km:.3f}"
    stop_str = f"{stop_date.isoformat()} 23:59" if stop_date == start_date else stop_date.isoformat()
    params = {
        "format": "json",
        "COMMAND": f"'{command.strip()}'",
        "OBJ_DATA": "'NO'",
        "MAKE_EPHEM": "'YES'",
        "EPHEM_TYPE": "'OBSERVER'",
        "CENTER": "'coord@399'",
        "COORD_TYPE": "'GEODETIC'",
        "SITE_COORD": f"'{site_coord}'",
        "START_TIME": f"'{start_date.isoformat()}'",
        "STOP_TIME": f"'{stop_str}'",
        "STEP_SIZE": f"'{step_size}'",
        "QUANTITIES": "'1,4,9'",
        "CSV_FORMAT": "'YES'",
    }
    try:
        resp = requests.get("https://ssd.jpl.nasa.gov/api/horizons.api", params=params, timeout=25)
        if resp.status_code != 200:
            return None, f"Erro na API Horizons (HTTP {resp.status_code})."
        data = resp.json()
        if "error" in data:
            return None, str(data["error"])
        result_txt = data.get("result", "")
        if "Multiple major-bodies" in result_txt or "Matching small-bodies" in result_txt:
            return None, "Múltiplos corpos encontrados no Horizons. Use o número/designação exata (ex: 3548)."
        if "$$SOE" not in result_txt or "$$EOE" not in result_txt:
            return None, "Horizons não retornou bloco de efemérides ($$SOE/$$EOE) para este objeto/período."
        block = result_txt.split("$$SOE", 1)[1].split("$$EOE", 1)[0].strip()
        rows = []
        for line in block.splitlines():
            parts = [p.strip() for p in line.split(",")]
            if len(parts) < 8:
                continue
            ra_parts = parts[3].split()
            dec_parts = parts[4].split()
            ra_fmt = f"{ra_parts[0]}h{ra_parts[1]}m{ra_parts[2]}s" if len(ra_parts) == 3 else parts[3]
            dec_fmt = f"{dec_parts[0]}d{dec_parts[1]}m{dec_parts[2]}s" if len(dec_parts) == 3 else parts[4]
            rows.append(
                {
                    "Datas": parts[0],
                    "RA": ra_fmt,
                    "Dec": dec_fmt,
                    "Azimute (°)": pd.to_numeric(parts[5], errors="coerce"),
                    "Elevação (°)": pd.to_numeric(parts[6], errors="coerce"),
                    "Magnitude Aparente": pd.to_numeric(parts[7], errors="coerce"),
                }
            )
        if not rows:
            return None, "Nenhuma linha de efeméride pôde ser interpretada."
        return pd.DataFrame(rows), None
    except Exception as exc:
        return None, f"Falha ao consultar JPL Horizons: {exc}"


def build_visibility_excel_bytes(df_export: pd.DataFrame, sheet_name: str = "Visibilidade") -> bytes:
    """Gera arquivo Excel (.xlsx) em memória com colunas formatadas."""
    ordered_cols = [
        "Datas",
        "Elevação (°)",
        "Magnitude Aparente",
        "Objeto",
        "Observatório",
        "Airmass",
        "Horário Pico (Local)",
        "Status",
        "Fonte",
    ]
    for c in ordered_cols:
        if c not in df_export.columns:
            df_export[c] = "Não informado"
    df_out = df_export[ordered_cols].copy()

    buffer = io.BytesIO()
    with pd.ExcelWriter(buffer, engine="openpyxl") as writer:
        df_out.to_excel(writer, sheet_name=sheet_name, index=False)
        ws = writer.sheets[sheet_name]
        for col_idx, col_name in enumerate(df_out.columns, start=1):
            col_letter = ws.cell(row=1, column=col_idx).column_letter
            max_len = max([len(str(col_name))] + [len(str(v)) for v in df_out[col_name].head(200).tolist()])
            ws.column_dimensions[col_letter].width = min(max_len + 4, 42)
    return buffer.getvalue()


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


def _parse_target_id(raw_query: str) -> Tuple[Optional[str], Optional[str]]:
    cleaned = re.sub(r"[()]", " ", raw_query).strip()
    cleaned = re.sub(r"\s+", " ", cleaned)
    m = re.match(r"^(\d+)\s*(.*)$", cleaned)
    if m:
        num = m.group(1)
        name = m.group(2).strip() or None
        return num, name
    return None, (cleaned or None)


def build_generic_excel_bytes(df: pd.DataFrame, sheet_name: str = "Dados") -> bytes:
    buf = io.BytesIO()
    with pd.ExcelWriter(buf, engine="openpyxl") as writer:
        df.to_excel(writer, sheet_name=sheet_name[:31], index=False)
        ws = writer.sheets[sheet_name[:31]]
        for idx, col in enumerate(df.columns, start=1):
            col_letter = ws.cell(row=1, column=idx).column_letter
            max_len = max([len(str(col))] + [len(str(v)) for v in df[col].head(200).tolist()])
            ws.column_dimensions[col_letter].width = min(max_len + 4, 48)
    return buf.getvalue()


def _image_to_base64(path: Path) -> str:
    if not path.exists():
        return ""
    return base64.b64encode(path.read_bytes()).decode("ascii")


def render_branding_header(lang: str) -> None:
    """Exibe cabeçalho escuro com ambos os logos remasterizados, nome completo do Grupo ORION e autoria."""
    tr = I18N.get(lang, I18N["pt"])
    orion_b64 = _image_to_base64(LOGO_ORION_PATH)
    nr_b64 = _image_to_base64(LOGO_NR_PATH)
    orion_img = (
        f'<img src="data:image/png;base64,{orion_b64}" alt="Logo ORION" '
        'style="width:70px;height:70px;border-radius:50%;border:1px solid rgba(56,189,248,0.45);object-fit:contain;" />'
        if orion_b64 else ""
    )
    nr_img = (
        f'<div style="width:70px;height:70px;border-radius:14px;background:#0A0F1E;'
        'border:1px solid rgba(148,163,184,0.35);display:flex;align-items:center;justify-content:center;padding:4px;">'
        f'<img src="data:image/png;base64,{nr_b64}" alt="Monograma NR" '
        'style="width:58px;height:58px;object-fit:contain;" /></div>'
        if nr_b64 else ""
    )
    st.markdown(
        f"""
        <div style="background:linear-gradient(90deg,#0A0F1E 0%,#111B33 50%,#0A0F1E 100%);
                    border:1px solid rgba(56,189,248,0.28);border-radius:18px;
                    padding:14px 20px;margin-bottom:10px;
                    display:flex;align-items:center;justify-content:space-between;gap:16px;flex-wrap:wrap;">
            <div style="display:flex;align-items:center;gap:14px;flex:1;min-width:260px;">
                {orion_img}
                <div>
                    <div style="color:#F8FAFC;font-size:1.18rem;font-weight:700;line-height:1.25;">
                        {GROUP_FULL_TITLE}
                    </div>
                    <div style="color:#38BDF8;font-size:0.88rem;font-weight:500;margin-top:4px;">
                        AstroPlan &nbsp;•&nbsp; {tr['authorship']}: {AUTHOR_NAME} &nbsp;•&nbsp;
                        <a href="mailto:{AUTHOR_EMAIL}" style="color:#7DD3FC;text-decoration:none;">{AUTHOR_EMAIL}</a>
                    </div>
                </div>
            </div>
            {nr_img}
        </div>
        """,
        unsafe_allow_html=True,
    )


def render_footer(attribution_key: str) -> None:
    """Rodapé obrigatório em todas as abas com notas traduzidas, fonte ativa, logos e autoria."""
    lang = st.session_state.get("app_lang", "pt")
    tr = I18N.get(lang, I18N["pt"])
    attr_map: Dict[str, str] = tr["attributions"]  # type: ignore[assignment]
    attr_html = attr_map.get(attribution_key, "")
    fonte_atual = st.session_state.get("active_data_source", "Excel (Observacoes_Astro.xlsx)")
    source_html = str(tr["source_line_html"]).format(source=fonte_atual)

    orion_b64 = _image_to_base64(LOGO_ORION_PATH)
    nr_b64 = _image_to_base64(LOGO_NR_PATH)
    orion_img = (
        f'<img src="data:image/png;base64,{orion_b64}" alt="Logo ORION" '
        'style="width:40px;height:40px;border-radius:50%;object-fit:contain;" />'
        if orion_b64 else ""
    )
    nr_img = (
        f'<div style="width:40px;height:40px;border-radius:10px;background:#0A0F1E;'
        'display:flex;align-items:center;justify-content:center;padding:2px;">'
        f'<img src="data:image/png;base64,{nr_b64}" alt="Monograma NR" '
        'style="width:34px;height:34px;object-fit:contain;" /></div>'
        if nr_b64 else ""
    )
    st.markdown(
        f"""
        <div style="margin-top:26px;background:#0A0F1E;border:1px solid rgba(148,163,184,0.28);
                    border-radius:16px;padding:14px 18px;text-align:center;">
            <div style="color:#CBD5E1;font-size:0.8rem;line-height:1.5;margin-bottom:8px;">
                {attr_html}
            </div>
            <div style="color:#7DD3FC;font-size:0.78rem;margin-bottom:10px;">
                {source_html}
            </div>
            <div style="border-top:1px solid rgba(148,163,184,0.2);padding-top:10px;
                        display:flex;align-items:center;justify-content:center;gap:14px;flex-wrap:wrap;">
                {orion_img}
                <div style="color:#F8FAFC;font-size:0.85rem;">
                    {tr['authorship']}: <strong>{AUTHOR_NAME}</strong> &nbsp;•&nbsp;
                    <a href="mailto:{AUTHOR_EMAIL}" style="color:#38BDF8;text-decoration:none;">{AUTHOR_EMAIL}</a>
                </div>
                {nr_img}
            </div>
        </div>
        """,
        unsafe_allow_html=True,
    )


def _default_group_articles() -> List[Dict[str, object]]:
    """Lista inicial solicitada (sem e-mails fictícios de colaboradores)."""
    return [
        {
            "id": "eurybates-ii",
            "title": "Artigo 3548 Eurybates II",
            "target_note": "Compartilhamento inicial: 8 pessoas",
            "overleaf_url": "",
            "drive_url": "",
            "allowed_emails": [ADMIN_EMAIL],
            "notes": "Adicione os e-mails dos 8 colaboradores e os links do Overleaf e Google Drive.",
        },
        {
            "id": "didymos-dimorphos",
            "title": "Artigo Didymos-Dimorphos",
            "target_note": "Compartilhamento inicial: 4 pessoas",
            "overleaf_url": "",
            "drive_url": "",
            "allowed_emails": [ADMIN_EMAIL],
            "notes": "Adicione os e-mails dos 4 colaboradores e os links do Overleaf e Google Drive.",
        },
    ]


def load_group_articles() -> List[Dict[str, object]]:
    if GROUP_ARTICLES_PATH.exists():
        try:
            data = json.loads(GROUP_ARTICLES_PATH.read_text(encoding="utf-8"))
            if isinstance(data, list) and data:
                return data
        except Exception:
            pass
    defaults = _default_group_articles()
    save_group_articles(defaults)
    return defaults


def save_group_articles(articles: List[Dict[str, object]]) -> None:
    GROUP_ARTICLES_PATH.write_text(
        json.dumps(articles, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )


def get_authenticated_user_email() -> str:
    """
    Obtém o e-mail verificado via Streamlit OIDC (st.user.email) quando configurado
    em .streamlit/secrets.toml [auth]. Caso contrário, permite identificação manual
    apenas para uso/teste local (lembre-se de ativar Google OIDC em produção!).
    """
    try:
        user_obj = getattr(st, "user", None)
        if user_obj is not None and getattr(user_obj, "is_logged_in", False):
            em = getattr(user_obj, "email", "") or ""
            if em:
                return em.strip().lower()
    except Exception:
        pass
    return st.session_state.get("local_user_email", "").strip().lower()


@st.cache_data(ttl=600, show_spinner=False)
def search_references_by_title(raw_query: str, strict_name: bool = True) -> Tuple[pd.DataFrame, Optional[str]]:
    num, name = _parse_target_id(raw_query)
    refs = []
    err_msg = None

    # 1. OpenAlex (title.search)
    try:
        if name and num and not strict_name:
            title_expr = f'"{name}" OR "({num})" OR "{num} {name}"'
        elif name:
            title_expr = f'"{name}"'
        else:
            title_expr = f'"{raw_query.strip()}"'
        oa_url = f"https://api.openalex.org/works?filter=title.search:{quote(title_expr)}&sort=cited_by_count:desc&per_page=30"
        resp = requests.get(oa_url, headers={"User-Agent": "AstroPlan/1.0"}, timeout=20)
        if resp.status_code == 200:
            for w in resp.json().get("results", []):
                title = (w.get("title") or "").strip()
                if not title:
                    continue
                authors = [
                    a.get("author", {}).get("display_name", "")
                    for a in (w.get("authorships") or [])[:4]
                    if a.get("author", {}).get("display_name")
                ]
                if len(w.get("authorships") or []) > 4:
                    authors.append("et al.")
                loc = w.get("primary_location") or {}
                venue = (loc.get("source") or {}).get("display_name") or "Periódico / Preprint"
                refs.append(
                    {
                        "Título": title,
                        "Autores": ", ".join(authors) or "Não informado",
                        "Ano": w.get("publication_year"),
                        "Periódico": venue,
                        "Citações": w.get("cited_by_count"),
                        "Fonte": "OpenAlex",
                        "DOI / Link": w.get("doi") or loc.get("landing_page_url") or "",
                    }
                )
        else:
            err_msg = f"OpenAlex HTTP {resp.status_code}"
    except Exception as exc:
        err_msg = f"OpenAlex: {exc}"

    # 2. arXiv (title search ti:)
    try:
        term = name or raw_query.strip()
        ax_url = f"https://export.arxiv.org/api/query?search_query=ti:{quote(chr(34) + term + chr(34))}&max_results=15&sortBy=submittedDate&sortOrder=descending"
        resp = requests.get(ax_url, headers={"User-Agent": "AstroPlan/1.0"}, timeout=20)
        if resp.status_code == 200:
            root = ET.fromstring(resp.text)
            ns = {"a": "http://www.w3.org/2005/Atom"}
            existing = {r["Título"].lower() for r in refs}
            for entry in root.findall("a:entry", ns):
                t_el = entry.find("a:title", ns)
                title = re.sub(r"\s+", " ", t_el.text.strip()) if t_el is not None and t_el.text else ""
                if not title or title.lower() in existing:
                    continue
                pub_el = entry.find("a:published", ns)
                year = int(pub_el.text[:4]) if pub_el is not None and pub_el.text else None
                id_el = entry.find("a:id", ns)
                link = id_el.text.strip() if id_el is not None and id_el.text else ""
                names = [n.text.strip() for n in entry.findall("a:author/a:name", ns) if n.text]
                a_str = ", ".join(names[:4]) + (", et al." if len(names) > 4 else "")
                refs.append(
                    {
                        "Título": title,
                        "Autores": a_str or "Não informado",
                        "Ano": year,
                        "Periódico": "arXiv",
                        "Citações": None,
                        "Fonte": "arXiv",
                        "DOI / Link": link,
                    }
                )
    except Exception:
        pass

    df_refs = pd.DataFrame(refs)
    if not df_refs.empty:
        df_refs = df_refs.sort_values(by=["Citações", "Ano"], ascending=[False, False], na_position="last").reset_index(drop=True)
    return df_refs, (err_msg if df_refs.empty else None)


@st.cache_data(ttl=600, show_spinner=False)
def fetch_neo_approaches(limit: int = 25) -> Tuple[pd.DataFrame, Optional[str]]:
    """Consulta aproximações próximas à Terra (NEO) ao vivo na API pública NASA/JPL CNEOS CAD."""
    url = f"https://ssd-api.jpl.nasa.gov/cad.api?dist-max=0.05&date-min=now&sort=date&limit={limit}"
    try:
        resp = requests.get(url, timeout=20)
        if resp.status_code != 200:
            return pd.DataFrame(), f"Erro na API JPL CAD (HTTP {resp.status_code})."
        payload = resp.json()
        fields = payload.get("fields") or []
        data = payload.get("data") or []
        if not fields or not data:
            return pd.DataFrame(), None
        df = pd.DataFrame(data, columns=fields)
        keep = [c for c in ["des", "cd", "dist", "v_rel", "h"] if c in df.columns]
        out = df[keep].rename(
            columns={
                "des": "Objeto",
                "cd": "Data (UT)",
                "dist": "Distância (AU)",
                "v_rel": "v_rel (km/s)",
                "h": "H (mag abs.)",
            }
        )
        return out, None
    except Exception as exc:
        return pd.DataFrame(), f"Falha ao consultar JPL CAD: {exc}"


@st.cache_data(ttl=600, show_spinner=False)
def fetch_sbdb_query_df(url: str) -> Tuple[pd.DataFrame, Optional[str]]:
    """Consulta o NASA/JPL SBDB Query API (cometas e classes de asteroides)."""
    try:
        resp = requests.get(url, timeout=20)
        if resp.status_code != 200:
            return pd.DataFrame(), f"Erro na API JPL SBDB Query (HTTP {resp.status_code})."
        payload = resp.json()
        fields = payload.get("fields") or []
        data = payload.get("data") or []
        if not fields or not data:
            return pd.DataFrame(), None
        df = pd.DataFrame(data, columns=fields)
        return df.rename(
            columns={
                "full_name": "Objeto",
                "class": "Classe",
                "H": "H",
                "q": "q (AU)",
                "e": "e",
                "i": "i (°)",
                "tp_cal": "Periélio",
            }
        ), None
    except Exception as exc:
        return pd.DataFrame(), f"Falha ao consultar JPL SBDB Query: {exc}"


def render_home_tab(tr: Dict[str, object]) -> None:
    st.markdown(f"## {tr['home_author_title']}")
    st.caption(str(tr["home_author_role"]))
    with st.container(border=True):
        st.write(str(tr["home_author_bio"]))
        st.link_button(str(tr["home_lattes_btn"]), NICOLI_LATTES_URL)

    st.divider()
    st.markdown(f"## {tr['home_orion_title']}")
    with st.container(border=True):
        st.write(str(tr["home_orion_bio"]))
        st.link_button(str(tr["home_orion_site_btn"]), ORION_SITE_URL)

    render_footer("home")


def render_comets_tab(tr: Dict[str, object], obj_df: pd.DataFrame, obs_df: pd.DataFrame) -> None:
    ct1, ct2, ct3, ct4 = st.tabs(tr["comet_tabs"])  # type: ignore[arg-type]

    with ct1:
        st.subheader("Bright comets in the coming 3 months")
        st.write(
            "The below table lists comets expected to become brighter than magnitude 15 in the coming 3 months. "
            "Query live NASA/JPL SBDB records below or visit MPC / COBS."
        )
        c1, c2 = st.columns([2, 1])
        if c1.button("Consultar Cometas (NASA/JPL SBDB)", key="btn_bright_comets", type="primary"):
            with st.spinner("Consultando NASA/JPL SBDB..."):
                df_c, err_c = fetch_sbdb_query_df(
                    "https://ssd-api.jpl.nasa.gov/sbdb_query.api?fields=full_name,class,H,q,e,i,tp_cal&sb-kind=c&sort=H&limit=20"
                )
                st.session_state["bright_comets_df"] = df_c
                st.session_state["bright_comets_err"] = err_c
        c2.link_button("Abrir COBS", "https://cobs.si/", use_container_width=True)
        if st.session_state.get("bright_comets_err"):
            st.error(st.session_state["bright_comets_err"])
        elif "bright_comets_df" in st.session_state and not st.session_state["bright_comets_df"].empty:
            st.dataframe(st.session_state["bright_comets_df"], use_container_width=True, hide_index=True)

        if ALLSKY_GLOBE_PATH.exists():
            st.image(
                str(ALLSKY_GLOBE_PATH),
                caption="All-sky chart (illustrative Mollweide projection with equatorial grid, ecliptic, and Milky Way).",
                use_container_width=True,
            )
        with st.expander("Terminology"):
            st.markdown(
                "- **delta**: Distance between comet and Earth in AU\n"
                "- **radius**: Distance between comet and Sun in AU\n"
                "- **magn**: Magnitude (brightness) estimate\n"
                "- **elong**: Elongation in degrees (angle Sun–Earth–comet)\n"
                "- **AU**: Astronomical Unit (149,597,870.7 km)\n"
                "- **Perihelion**: Date when the comet is closest to the Sun"
            )
        render_footer("comets_bright")

    with ct2:
        st.subheader("Recently discovered comets (past 6 months)")
        st.markdown(
            "For possible comets still needing confirmation, see: "
            "[MPC PCCP Tabular](https://www.minorplanetcenter.net/iau/NEO/pccp_tabular.html)"
        )
        if st.button("Consultar Cometas Recentes (NASA/JPL SBDB)", key="btn_new_comets", type="primary"):
            with st.spinner("Consultando NASA/JPL SBDB..."):
                df_n, err_n = fetch_sbdb_query_df(
                    "https://ssd-api.jpl.nasa.gov/sbdb_query.api?fields=full_name,class,H,q,e,i,tp_cal&sb-kind=c&sort=-tp&limit=20"
                )
                st.session_state["new_comets_df"] = df_n
                st.session_state["new_comets_err"] = err_n
        if st.session_state.get("new_comets_err"):
            st.error(st.session_state["new_comets_err"])
        elif "new_comets_df" in st.session_state and not st.session_state["new_comets_df"].empty:
            st.dataframe(st.session_state["new_comets_df"], use_container_width=True, hide_index=True)

        if ALLSKY_GLOBE_PATH.exists():
            st.image(
                str(ALLSKY_GLOBE_PATH),
                caption="All-sky chart (illustrative Mollweide projection).",
                use_container_width=True,
            )
        with st.expander("Terminology"):
            st.markdown(
                "- **delta**: Distance between comet and Earth in AU\n"
                "- **radius**: Distance between comet and Sun in AU\n"
                "- **magn**: Magnitude (brightness) estimate\n"
                "- **elong**: Elongation in degrees (angle Sun–Earth–comet)\n"
                "- **AU**: Astronomical Unit (149,597,870.7 km)\n"
                "- **Perihelion**: Date when the comet is closest to the Sun\n"
                "- **H₀**: Absolute magnitude (magnitude at a distance of 1 AU)"
            )
        render_footer("comets_new")

    with ct3:
        st.subheader("Orbital elements for software packages")
        links = [
            ("Minor Planet Center (Soft00Cmt)", "https://www.minorplanetcenter.net/iau/Ephemerides/Comets/Soft00Cmt.txt"),
            ("Guide (Project Pluto)", "https://www.projectpluto.com/"),
            ("Starry Night (Sienna Software)", "https://starrynight.com/"),
            ("TheSky (Software Bisque) ¹", "https://www.bisque.com/"),
            ("MegaStar V4.x (E.L.B. Software)", "https://www.willbell.com/"),
            ("SkyMap (SkyMap Software)", "https://www.skymap.com/"),
            ("Xephem (E. Downey)", "https://www.clearskyinstitute.com/xephem/"),
            ("SkyTools v2 (Skyhound) ²", "https://www.skyhound.com/"),
            ("KStars (KDE) ³", "https://kstars.kde.org/"),
        ]
        for label, url in links:
            st.markdown(f"- [{label}]({url})")
        st.caption(
            "¹ TheSky6 does not allow loading more than 1000 comets or e > 2 (no 2I/Borisov). TheSkyX supports up to 1100 comets with e <= 5.\n\n"
            "² Format for retired version 2 only. Later versions fetch data directly from Skyhound.\n\n"
            "³ Disable 'Auto Online Update' in KStars solar system settings and replace `comets.dat`."
        )
        render_footer("comets_elements")

    with ct4:
        st.subheader("Comet observations (Observacoes_Astro.xlsx)")
        st.caption(
            "Contadores calculados exclusivamente a partir do seu próprio banco de dados local "
            "(sem misturar estatísticas pessoais de terceiros)."
        )
        comet_mask_obj = obj_df["tipo"].astype(str).str.lower().str.contains("comet|cometa", na=False)
        comet_names = set(obj_df.loc[comet_mask_obj, "nome"].astype(str).str.strip().str.lower())
        obs_names = obs_df["objeto"].astype(str).str.strip().str.lower() if not obs_df.empty else pd.Series([], dtype=str)
        comet_obs_mask = obs_names.isin(comet_names) | obs_names.str.startswith("c/") | obs_names.str.match(r"^\d+p")
        comet_obs_df = obs_df[comet_obs_mask] if not obs_df.empty else pd.DataFrame()

        k1, k2, k3 = st.columns(3)
        k1.metric("Cometas no catálogo", int(comet_mask_obj.sum()))
        k2.metric("Cometas únicos observados", int(comet_obs_df["objeto"].nunique()) if not comet_obs_df.empty else 0)
        k3.metric("Sessões registradas", int(len(comet_obs_df)))

        with st.expander("Terminology"):
            st.markdown(
                "- **magnitude**: brightness estimate of the comet\n"
                "- **coma**: size estimate of the comet's coma, measured in arcminutes\n"
                "- **condensation**: degree of condensation (0 = completely diffuse, 9 = completely stellar)"
            )
        render_footer("comets_obs")


def render_asteroids_tab(tr: Dict[str, object], obj_df: pd.DataFrame) -> None:
    ast_tabs = st.tabs(tr["ast_tabs"])  # type: ignore[arg-type]
    specs = [
        ("bright", "MBA", "Objetos mais brilhantes (H crescente) — MBA"),
        ("neo_cad", "CAD", "Aproximações próximas à Terra (NASA/JPL CNEOS CAD)"),
        ("bright_neo", "APO", "NEOs brilhantes (Apollo/Amor/Aten) — NASA/JPL SBDB"),
        ("tno", "TNO", "Objetos Transnetunianos (TNO)"),
        ("mba", "MBA", "Cinturão Principal (Main Belt Asteroids)"),
        ("tjn", "TJN", "Troianos de Júpiter (Jupiter Trojans)"),
    ]
    for tab_obj, (key, sb_class, heading) in zip(ast_tabs, specs):
        with tab_obj:
            st.subheader(heading)
            if sb_class == "CAD":
                if st.button("Carregar aproximações NEO ao vivo (NASA/JPL CAD)", key="btn_neo_cad", type="primary"):
                    with st.spinner("Consultando NASA/JPL CAD..."):
                        df_neo, err_neo = fetch_neo_approaches(limit=25)
                        st.session_state["neo_cad_df"] = df_neo
                        st.session_state["neo_cad_err"] = err_neo
                if st.session_state.get("neo_cad_err"):
                    st.error(st.session_state["neo_cad_err"])
                elif "neo_cad_df" in st.session_state and not st.session_state["neo_cad_df"].empty:
                    st.dataframe(st.session_state["neo_cad_df"], use_container_width=True, hide_index=True)
            else:
                if st.button(f"Consultar NASA/JPL SBDB ({sb_class})", key=f"btn_ast_{key}", type="primary"):
                    with st.spinner(f"Consultando classe {sb_class} no JPL SBDB..."):
                        url = f"https://ssd-api.jpl.nasa.gov/sbdb_query.api?fields=full_name,class,H,q,e,i,tp_cal&sb-kind=a&sb-class={sb_class}&sort=H&limit=20"
                        df_a, err_a = fetch_sbdb_query_df(url)
                        st.session_state[f"ast_df_{key}"] = df_a
                        st.session_state[f"ast_err_{key}"] = err_a
                if st.session_state.get(f"ast_err_{key}"):
                    st.error(st.session_state[f"ast_err_{key}"])
                elif f"ast_df_{key}" in st.session_state and not st.session_state[f"ast_df_{key}"].empty:
                    st.dataframe(st.session_state[f"ast_df_{key}"], use_container_width=True, hide_index=True)

            # Filtro correspondente no catálogo local
            local_df = obj_df.copy()
            if key == "bright":
                local_df = local_df.sort_values("magnitude", ascending=True, na_position="last").head(15)
            elif key == "bright_neo":
                local_df = local_df[local_df["tipo"].astype(str).str.lower().str.contains("neo", na=False)]
            elif key == "tno":
                local_df = local_df[local_df["tipo"].astype(str).str.lower().str.contains("tno|trans", na=False)]
            elif key == "mba":
                local_df = local_df[local_df["tipo"].astype(str).str.lower().str.contains("asteroide|main|cint", na=False)]
            elif key == "tjn":
                local_df = local_df[
                    local_df["tipo"].astype(str).str.lower().str.contains("tro", na=False)
                    | local_df["nome"].astype(str).str.lower().str.contains("eurybates", na=False)
                ]
            if not local_df.empty:
                st.markdown(f"**No seu catálogo local ({len(local_df)}):**")
                st.dataframe(local_df, use_container_width=True, hide_index=True)
            render_footer("asteroids")


# ==============================================================================
# INTERFACE PRINCIPAL (HOME • COMETAS • ASTEROIDES • GRUPO ORION)
# ==============================================================================
objetos_df, observatorios_df, observacoes_df, fonte_dados = load_data()
st.session_state["active_data_source"] = fonte_dados

if "app_lang" not in st.session_state:
    st.session_state["app_lang"] = "pt"

# Seletor de idioma no canto superior direito (Português como versão oficial)
_hdr_spacer, _hdr_lang = st.columns([5, 1.4])
with _hdr_lang:
    selected_lang = st.selectbox(
        "Idioma / Language / Idioma",
        options=list(LANG_OPTIONS.keys()),
        index=list(LANG_OPTIONS.keys()).index(st.session_state["app_lang"]),
        format_func=lambda k: LANG_OPTIONS[k],
        key="app_lang_select",
        label_visibility="collapsed",
    )
    if selected_lang != st.session_state["app_lang"]:
        st.session_state["app_lang"] = selected_lang
        st.rerun()

active_lang = st.session_state["app_lang"]
tr = I18N.get(active_lang, I18N["pt"])

render_branding_header(active_lang)

main_home, main_comets, main_asteroids, main_orion = st.tabs(tr["main_tabs"])  # type: ignore[arg-type]

with main_home:
    render_home_tab(tr)

with main_comets:
    render_comets_tab(tr, objetos_df, observacoes_df)

with main_asteroids:
    render_asteroids_tab(tr, objetos_df)

with main_orion:
    tab1, tab2, tab3, tab4, tab5, tab6, tab7, tab8 = st.tabs(tr["tabs"])  # type: ignore[arg-type]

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

    render_footer("dashboard")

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

    render_footer("catalog")

# ------------------------------------------------------------------------------
# ABA 3: PLANEJADOR DE VISIBILIDADE
# ------------------------------------------------------------------------------
with tab3:
    # Consulta NASA/JPL Small-Body Database Lookup + Horizons
    with st.expander("🛰️ Consultar Base NASA/JPL (Small-Body Database Lookup & Horizons)", expanded=True):
        sc1, sc2, sc3 = st.columns([3, 1.5, 1])
        sbdb_query = sc1.text_input(
            "Buscar asteroide/cometa no SBDB:",
            placeholder="Ex: 3548 Eurybates, 623 Chimaera, 13294 Rockox, 433 Eros",
            key="sbdb_query_input",
        )
        sbdb_site_name = sc2.selectbox(
            "Observatório para efemérides:",
            observatorios_df["nome"].tolist() if not observatorios_df.empty else ["Não informado"],
            key="sbdb_site_select",
        )
        buscar_sbdb = sc3.button("Buscar SBDB", use_container_width=True)

        if buscar_sbdb:
            with st.spinner("Consultando JPL Small-Body Database..."):
                info, err = query_jpl_sbdb(sbdb_query)
                if err:
                    st.error(err)
                else:
                    st.session_state["sbdb_info"] = info
                    st.session_state.pop("horizons_df", None)

        if "sbdb_info" in st.session_state:
            info = st.session_state["sbdb_info"]
            st.success(f"**{info['fullname']}** — Classe: `{info['orbit_class']}` • [Abrir no JPL SBDB]({info['sbdb_url']})")
            m1, m2, m3, m4 = st.columns(4)
            m1.metric("Mag. Absoluta (H)", f"{info['H']:.2f}" if pd.notna(info["H"]) else "—")
            m2.metric("Diâmetro (km)", f"{info['diameter_km']:.2f}" if pd.notna(info["diameter_km"]) else "—")
            m3.metric("Semieixo maior (a)", f"{info['a_au']:.3f} AU" if pd.notna(info["a_au"]) else "—")
            m4.metric("Excentricidade (e)", f"{info['e']:.3f}" if pd.notna(info["e"]) else "—")

            b_col1, b_col2 = st.columns(2)
            puxar_horizons = b_col1.button("Puxar Efemérides Reais (JPL Horizons)", type="primary", use_container_width=True)
            salvar_sbdb = b_col2.button("Adicionar Objeto ao Catálogo", use_container_width=True)

            if puxar_horizons and not observatorios_df.empty:
                s_row = observatorios_df[observatorios_df["nome"] == sbdb_site_name].iloc[0]
                d_i = st.session_state.get("planner_data_ini", dt.date.today())
                d_f = st.session_state.get("planner_data_fim", dt.date.today() + dt.timedelta(days=14))
                with st.spinner("Consultando efemérides topocêntricas no JPL Horizons..."):
                    hdf, herr = query_jpl_horizons(
                        command=str(info["des"]),
                        lat_deg=float(s_row["latitude"]),
                        lon_deg=float(s_row["longitude"]),
                        alt_m=float(s_row.get("altitude_m", 0.0) or 0.0),
                        start_date=d_i,
                        stop_date=d_f,
                    )
                    if herr:
                        st.error(herr)
                    else:
                        hdf["Objeto"] = info["fullname"]
                        hdf["Observatório"] = sbdb_site_name
                        hdf["Airmass"] = hdf["Elevação (°)"].apply(
                            lambda el: round(1.0 / np.sin(np.radians(el)), 2) if pd.notna(el) and el > 2.0 else None
                        )
                        hdf["Horário Pico (Local)"] = "UT (Horizons)"
                        hdf["Status"] = hdf["Elevação (°)"].apply(
                            lambda el: "✅ Visível" if pd.notna(el) and el >= 35.0 else ("⚠️ Parcial" if pd.notna(el) and el >= 30.0 else "❌ Não visível")
                        )
                        hdf["Fonte"] = "JPL Horizons"
                        st.session_state["horizons_df"] = hdf

            if salvar_sbdb:
                ra_save = "Não informado"
                dec_save = "Não informado"
                mag_save = float(info["H"]) if pd.notna(info["H"]) else np.nan
                if "horizons_df" in st.session_state and not st.session_state["horizons_df"].empty:
                    first_h = st.session_state["horizons_df"].iloc[0]
                    ra_save = str(first_h["RA"])
                    dec_save = str(first_h["Dec"])
                    if pd.notna(first_h["Magnitude Aparente"]):
                        mag_save = float(first_h["Magnitude Aparente"])
                nova_linha = pd.DataFrame(
                    [
                        {
                            "id_objeto": int(len(objetos_df) + 1),
                            "nome": str(info["fullname"]),
                            "ra": ra_save,
                            "dec": dec_save,
                            "tipo": str(info["orbit_class"]),
                            "magnitude": mag_save,
                            "observatorios_observados": "Não informado",
                            "link_fonte": str(info["sbdb_url"]),
                            "tempo_total_obs_h": 0.0,
                        }
                    ]
                )
                save_to_excel(pd.concat([objetos_df, nova_linha], ignore_index=True), observatorios_df, observacoes_df)
                st.success(f"'{info['fullname']}' salvo no catálogo!")

            if "horizons_df" in st.session_state:
                hdf_show = st.session_state["horizons_df"]
                st.dataframe(hdf_show, use_container_width=True, hide_index=True)
                xlsx_horizons = build_visibility_excel_bytes(hdf_show, sheet_name="Efemerides_Horizons")
                st.download_button(
                    label="📥 Baixar Efemérides Horizons em Excel (.xlsx)",
                    data=xlsx_horizons,
                    file_name=f"efemerides_{str(info['des']).replace(' ', '_')}.xlsx",
                    mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                )

    st.divider()
    modo = st.radio(
        "Modo de Pesquisa:",
        ["Pesquisar por Objeto", "Pesquisar por Observatório"],
        horizontal=True,
    )

    p1, p2, p3 = st.columns(3)
    with p1:
        data_ini = st.date_input("Data inicial", value=dt.date.today(), key="planner_data_ini")
    with p2:
        data_fim = st.date_input("Data final", value=dt.date.today() + dt.timedelta(days=14), key="planner_data_fim")
    with p3:
        elev_min = st.slider("Elevação mínima (°)", min_value=10, max_value=70, value=30, step=5)

    if data_fim < data_ini:
        st.error("A data final deve ser igual ou posterior à data inicial.")
    elif modo == "Pesquisar por Objeto":
        usar_manual = st.checkbox("Digitar RA/Dec manualmente")
        alvo_mag = None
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
                alvo_mag = None if pd.isna(row_obj["magnitude"]) else float(row_obj["magnitude"])
                st.caption(f"Coordenadas: **RA `{alvo_ra}`** • **Dec `{alvo_dec}`** • Mag `{row_obj['magnitude']}`")

        if st.button("Calcular Visibilidade nos Observatórios", type="primary"):
            coord, err = parse_skycoord_safe(alvo_ra, alvo_dec)
            if err or coord is None:
                st.error(err)
            else:
                resultados = []
                export_rows = []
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
                        for nr in res["nightly_rows"]:
                            export_rows.append(
                                {
                                    "Datas": nr["Datas"],
                                    "Elevação (°)": nr["Elevação (°)"],
                                    "Magnitude Aparente": alvo_mag,
                                    "Objeto": alvo_nome,
                                    "Observatório": site_row["nome"],
                                    "Airmass": nr["Airmass"],
                                    "Horário Pico (Local)": nr["Horário Pico (Local)"],
                                    "Status": nr["Status"],
                                    "Fonte": "Astropy/Astroplan",
                                }
                            )
                        curvas[site_row["nome"]] = (res["curve"], res["melhor_noite"])

                st.session_state["vis_obj_res"] = pd.DataFrame(resultados)
                st.session_state["vis_obj_export_df"] = pd.DataFrame(export_rows)
                st.session_state["vis_obj_curves"] = curvas
                st.session_state["vis_obj_name"] = alvo_nome
                st.session_state["vis_obj_elev"] = float(elev_min)

        if "vis_obj_res" in st.session_state:
            st.dataframe(st.session_state["vis_obj_res"], use_container_width=True, hide_index=True)
            if "vis_obj_export_df" in st.session_state and not st.session_state["vis_obj_export_df"].empty:
                xlsx_bytes = build_visibility_excel_bytes(st.session_state["vis_obj_export_df"], sheet_name="Visibilidade")
                st.download_button(
                    label="📥 Exportar Planejamento em Excel (.xlsx) — Datas, Elevação, Magnitude, Objeto e Observatório",
                    data=xlsx_bytes,
                    file_name="planejador_visibilidade.xlsx",
                    mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                )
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
                export_rows = []
                curvas_site = {}
                with st.spinner("Avaliando catálogo..."):
                    for _, o_row in objetos_df.iterrows():
                        obj_mag = None if pd.isna(o_row["magnitude"]) else float(o_row["magnitude"])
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
                        for nr in res["nightly_rows"]:
                            export_rows.append(
                                {
                                    "Datas": nr["Datas"],
                                    "Elevação (°)": nr["Elevação (°)"],
                                    "Magnitude Aparente": obj_mag,
                                    "Objeto": o_row["nome"],
                                    "Observatório": site_escolhido,
                                    "Airmass": nr["Airmass"],
                                    "Horário Pico (Local)": nr["Horário Pico (Local)"],
                                    "Status": nr["Status"],
                                    "Fonte": "Astropy/Astroplan",
                                }
                            )
                        curvas_site[o_row["nome"]] = (res["curve"], res["melhor_noite"])

                st.session_state["vis_site_res"] = pd.DataFrame(linhas)
                st.session_state["vis_site_export_df"] = pd.DataFrame(export_rows)
                st.session_state["vis_site_curves"] = curvas_site
                st.session_state["vis_site_name"] = site_escolhido
                st.session_state["vis_site_elev"] = float(elev_min)

            if "vis_site_res" in st.session_state:
                st.dataframe(st.session_state["vis_site_res"], use_container_width=True, hide_index=True)
                if "vis_site_export_df" in st.session_state and not st.session_state["vis_site_export_df"].empty:
                    xlsx_bytes = build_visibility_excel_bytes(st.session_state["vis_site_export_df"], sheet_name="Visibilidade_Local")
                    st.download_button(
                        label="📥 Exportar Planejamento em Excel (.xlsx) — Datas, Elevação, Magnitude, Objeto e Observatório",
                        data=xlsx_bytes,
                        file_name="planejador_por_observatorio.xlsx",
                        mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    )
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

    render_footer("planner")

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

    render_footer("register")

# ------------------------------------------------------------------------------
# ABA 5: DAMIT & ALCDEF (LINKS DIRETOS)
# ------------------------------------------------------------------------------
with tab5:
    st.subheader("🔗 Portais Oficiais: DAMIT, ALCDEF, MPC, JPL & VizieR")
    st.caption(
        "Como DAMIT e ALCDEF não oferecem API pública de consulta automática, reunimos abaixo "
        "os links diretos para pesquisa rápida nos próprios sites oficiais."
    )

    lc1, lc2 = st.columns(2)
    with lc1:
        with st.container(border=True):
            st.markdown("### 🧊 DAMIT — Modelos de Forma 3D")
            st.write(
                "Database of Asteroid Models from Inversion Techniques (Charles University, Praga). "
                "Consulte modelos 3D, orientação do polo (λ, β), período sideral e arquivos de malha."
            )
            b1, b2 = st.columns(2)
            b1.link_button("Abrir Portal DAMIT", "https://damit.cuni.cz/projects/damit/", use_container_width=True)
            b2.link_button("Lista de Asteroides", "https://damit.cuni.cz/projects/damit/asteroids", use_container_width=True)

        with st.container(border=True):
            st.markdown("### 🌍 MPC — Minor Planet Center")
            st.write("Designações oficiais, elementos orbitais e circulares (MPEC) de asteroides e cometas.")
            b3, b4 = st.columns(2)
            b3.link_button("Abrir MPC", "https://www.minorplanetcenter.net/iau/mpc.html", use_container_width=True)
            b4.link_button("Database Search", "https://www.minorplanetcenter.net/db_search", use_container_width=True)

    with lc2:
        with st.container(border=True):
            st.markdown("### 📈 ALCDEF — Curvas de Luz")
            st.write(
                "Asteroid Lightcurve Data Exchange Format. Consulte arquivos fotométricos por número ou nome, "
                "verifique anos observados, filtros/bandas, ângulo de fase, PABL, PABB e contato."
            )
            b5, b6 = st.columns(2)
            b5.link_button("Abrir Portal ALCDEF", "https://alcdef.org/", use_container_width=True)
            b6.link_button("Buscar Objeto no ALCDEF", "https://alcdef.org/php/alcdef_GenerateALCDEFPage.php", use_container_width=True)

        with st.container(border=True):
            st.markdown("### 🛰️ NASA/JPL & VizieR (CDS)")
            st.write("Consultas diretas ao SBDB Lookup, JPL Horizons e catálogos estelares (UCAC4, Gaia DR3).")
            b7, b8, b9 = st.columns(3)
            b7.link_button("JPL SBDB", "https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/", use_container_width=True)
            b8.link_button("Horizons", "https://ssd.jpl.nasa.gov/horizons/app.html#/", use_container_width=True)
            b9.link_button("VizieR", "https://vizier.cds.unistra.fr/viz-bin/VizieR", use_container_width=True)

    render_footer("links")

# ------------------------------------------------------------------------------
# ABA 6: ARTIGOS DO GRUPO (ACESSO RESTRITO POR E-MAIL)
# ------------------------------------------------------------------------------
with tab6:
    st.subheader("🤝 Artigos do Grupo — Links do Overleaf & Google Drive")
    st.caption(
        f"Apenas **{ADMIN_EMAIL}** pode adicionar ou remover e-mails autorizados, editar links "
        "ou criar/remover projetos de artigo."
    )

    articles = load_group_articles()
    active_email = get_authenticated_user_email()
    is_oidc = bool(
        getattr(getattr(st, "user", None), "is_logged_in", False)
        and getattr(getattr(st, "user", None), "email", "")
    )

    with st.container(border=True):
        if is_oidc:
            st.success(f"Sessão autenticada via OIDC: **{active_email}**")
            if st.button("Sair", key="oidc_logout_btn"):
                st.logout()
        else:
            st.warning(
                "Modo de identificação local (sem login Google OIDC configurado). "
                "Para proteção real no deploy público do Streamlit Community Cloud, "
                "configure `[auth]` em **Secrets** para ativar `st.login()` / `st.user.email`."
            )
            ac_in, ac_btn = st.columns([3, 1])
            typed_email = ac_in.text_input(
                "Informe seu e-mail para acessar seus artigos:",
                value=active_email,
                placeholder="seu.email@unesp.br",
                key="group_email_field",
            )
            if ac_btn.button("Entrar", type="primary", use_container_width=True, key="group_email_btn"):
                st.session_state["local_user_email"] = typed_email.strip().lower()
                st.rerun()

    active_email = get_authenticated_user_email()
    is_admin = active_email == ADMIN_EMAIL.lower()

    if is_admin:
        st.success(f"🔑 Modo **Administradora** ativo ({ADMIN_EMAIL}). Você pode gerenciar artigos, links e acessos.")
        with st.expander("➕ Criar Novo Artigo do Grupo"):
            with st.form("form_new_group_article"):
                na_title = st.text_input("Título do artigo *")
                na_target = st.text_input("Meta de colaboradores (ex: Compartilhamento inicial: 6 pessoas)")
                na_ov = st.text_input("Link do Overleaf", placeholder="https://www.overleaf.com/...")
                na_dr = st.text_input("Link do Google Drive (dados)", placeholder="https://drive.google.com/...")
                na_notes = st.text_area("Observações")
                if st.form_submit_button("Criar Artigo", type="primary"):
                    if not na_title.strip():
                        st.error("Informe o título do artigo.")
                    else:
                        slug = re.sub(r"[^a-z0-9]+", "-", na_title.lower()).strip("-") or f"artigo-{len(articles)+1}"
                        articles.append(
                            {
                                "id": f"{slug}-{len(articles)+1}",
                                "title": na_title.strip(),
                                "target_note": na_target.strip() or "Compartilhamento restrito",
                                "overleaf_url": na_ov.strip(),
                                "drive_url": na_dr.strip(),
                                "allowed_emails": [ADMIN_EMAIL],
                                "notes": na_notes.strip(),
                            }
                        )
                        save_group_articles(articles)
                        st.success(f"Artigo '{na_title}' criado!")
                        st.rerun()

    visible_articles = [
        a for a in articles
        if is_admin or (active_email and active_email in [e.strip().lower() for e in a.get("allowed_emails", [])])
    ]

    if not visible_articles:
        if not active_email:
            st.info("Informe seu e-mail acima para visualizar os artigos liberados para você.")
        else:
            st.error(
                f"O e-mail **{active_email}** não possui artigos liberados no momento. "
                f"Solicite acesso para **{ADMIN_EMAIL}**."
            )
    else:
        for idx, art in enumerate(visible_articles):
            art_id = str(art.get("id", idx))
            members = [str(e).strip().lower() for e in art.get("allowed_emails", []) if str(e).strip()]
            with st.container(border=True):
                h_col1, h_col2 = st.columns([4, 1])
                h_col1.markdown(f"### 📄 {art.get('title', 'Artigo')}")
                h_col1.caption(f"{art.get('target_note', '')} • **{len(members)}** e-mail(s) com acesso")
                if art.get("notes"):
                    st.write(art["notes"])

                l_col1, l_col2 = st.columns(2)
                ov_url = str(art.get("overleaf_url", "")).strip()
                dr_url = str(art.get("drive_url", "")).strip()
                if ov_url:
                    l_col1.link_button("📝 Abrir no Overleaf", ov_url, use_container_width=True)
                else:
                    l_col1.button("📝 Overleaf não cadastrado", disabled=True, use_container_width=True, key=f"ov_empty_{art_id}")
                if dr_url:
                    l_col2.link_button("📁 Abrir Drive (Dados)", dr_url, use_container_width=True)
                else:
                    l_col2.button("📁 Drive não cadastrado", disabled=True, use_container_width=True, key=f"dr_empty_{art_id}")

                if is_admin:
                    with st.expander(f"⚙️ Gerenciar links e acessos — {art.get('title', '')}"):
                        with st.form(f"form_links_{art_id}"):
                            new_ov = st.text_input("Link do Overleaf", value=ov_url, key=f"in_ov_{art_id}")
                            new_dr = st.text_input("Link do Google Drive (dados)", value=dr_url, key=f"in_dr_{art_id}")
                            new_notes = st.text_area("Notas", value=str(art.get("notes", "")), key=f"in_nt_{art_id}")
                            if st.form_submit_button("Salvar Links"):
                                art["overleaf_url"] = new_ov.strip()
                                art["drive_url"] = new_dr.strip()
                                art["notes"] = new_notes.strip()
                                save_group_articles(articles)
                                st.success("Links atualizados!")
                                st.rerun()

                        st.markdown("**E-mails com acesso:**")
                        for m_email in members:
                            mc1, mc2 = st.columns([4, 1])
                            mc1.write(f"• {m_email}" + (" *(admin)*" if m_email == ADMIN_EMAIL.lower() else ""))
                            if m_email != ADMIN_EMAIL.lower():
                                if mc2.button("Remover", key=f"rm_{art_id}_{m_email}"):
                                    art["allowed_emails"] = [e for e in members if e != m_email]
                                    save_group_articles(articles)
                                    st.rerun()

                        add_c1, add_c2 = st.columns([3, 1])
                        new_member = add_c1.text_input(
                            "Adicionar e-mail colaborador:",
                            placeholder="colaborador@instituicao.br",
                            key=f"add_em_{art_id}",
                        )
                        if add_c2.button("Adicionar", key=f"add_btn_{art_id}", use_container_width=True):
                            em_clean = new_member.strip().lower()
                            if not em_clean or "@" not in em_clean or "." not in em_clean:
                                st.error("Informe um e-mail válido.")
                            elif em_clean in members:
                                st.info("Este e-mail já tem acesso.")
                            else:
                                art["allowed_emails"] = members + [em_clean]
                                save_group_articles(articles)
                                st.success(f"Acesso liberado para {em_clean}!")
                                st.rerun()

                        if st.button("🗑️ Excluir este artigo", key=f"del_art_{art_id}"):
                            articles = [a for a in articles if a.get("id") != art.get("id")]
                            save_group_articles(articles)
                            st.rerun()

    render_footer("group_articles")

# ------------------------------------------------------------------------------
# ABA 7: REFERÊNCIAS CIENTÍFICAS (OPENALEX & ARXIV)
# ------------------------------------------------------------------------------
with tab7:
    st.subheader("📄 Referências Científicas (Nome ou Número no Título)")
    st.caption("Consulta OpenAlex e arXiv filtrando publicações que citam diretamente o objeto no título — útil como base bibliográfica para artigos.")
    rc1, rc2 = st.columns([3, 1])
    ref_q = rc1.text_input("Nome ou número do asteroide/cometa:", value="3548 Eurybates", key="ref_q_input")
    strict_title = st.checkbox("Exigir nome do objeto no título (mais preciso)", value=True)
    if rc2.button("Buscar Artigos", type="primary", use_container_width=True):
        with st.spinner("Buscando artigos em OpenAlex e arXiv..."):
            rdf, rerr = search_references_by_title(ref_q, strict_name=strict_title)
            st.session_state["refs_df"] = rdf
            st.session_state["refs_err"] = rerr

    if st.session_state.get("refs_err"):
        st.error(st.session_state["refs_err"])
    if "refs_df" in st.session_state:
        rdf = st.session_state["refs_df"]
        if not rdf.empty:
            st.success(f"**{len(rdf)}** referências encontradas para **{ref_q}**.")
            st.dataframe(rdf, use_container_width=True, hide_index=True)
            st.download_button(
                "📥 Baixar Referências em Excel (.xlsx)",
                data=build_generic_excel_bytes(rdf, sheet_name="Referencias"),
                file_name=f"referencias_{re.sub(r'[^a-zA-Z0-9]+', '_', ref_q)}.xlsx",
                mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            )
        elif not st.session_state.get("refs_err"):
            st.info("Nenhum artigo encontrado com esse título. Tente desmarcar o filtro estrito acima.")

    render_footer("references")

# ------------------------------------------------------------------------------
# ABA 8: EQUIPE & AGRADECIMENTOS — GRUPO ORION
# ------------------------------------------------------------------------------
with tab8:
    st.subheader(str(tr["ack_title"]))
    st.caption(str(tr["ack_subtitle"]))
    st.info(str(tr["ack_body"]))

    orion_filter = st.text_input(str(tr["ack_search"]), key="orion_member_filter")
    q_low = orion_filter.strip().lower()

    res_rows = [
        m for m in ORION_RESEARCHERS
        if not q_low or q_low in f"{m['Nome']} {m['Instituição']}".lower()
    ]
    stu_rows = [
        m for m in ORION_STUDENTS
        if not q_low or q_low in f"{m['Nome']} {m['Instituição']}".lower()
    ]

    st.markdown(f"### {tr['ack_researchers_heading']} ({len(res_rows)})")
    if res_rows:
        st.dataframe(
            pd.DataFrame(res_rows),
            use_container_width=True,
            hide_index=True,
            column_config={"Lattes": st.column_config.LinkColumn("Currículo Lattes")},
        )

    st.markdown(f"### {tr['ack_students_heading']} ({len(stu_rows)})")
    if stu_rows:
        st.dataframe(
            pd.DataFrame(stu_rows),
            use_container_width=True,
            hide_index=True,
            column_config={"Lattes": st.column_config.LinkColumn("Currículo Lattes")},
        )

    st.divider()
    st.markdown(f"### {tr['ack_pubs_heading']} ({len(ORION_PUBLICATIONS)})")
    st.dataframe(pd.DataFrame(ORION_PUBLICATIONS), use_container_width=True, hide_index=True)

    render_footer("acknowledgments")



