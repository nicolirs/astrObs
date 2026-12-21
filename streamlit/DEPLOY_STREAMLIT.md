# Guia Rápido de Deploy — GitHub + Streamlit Community Cloud

## 1. Estrutura do Repositório no GitHub
Suba os seguintes arquivos em um repositório público (ou privado) no GitHub:
```text
seu-repositorio/
├── app.py
├── requirements.txt
└── Observacoes_Astro.xlsx   # Opcional (caso use arquivo local em vez do Google Sheets)
```

## 2. Subir para o GitHub
```bash
git init
git add app.py requirements.txt Observacoes_Astro.xlsx
git commit -m "Versão inicial do Planejador Astronômico"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/SEU_REPO.git
git push -u origin main
```

## 3. Deploy Gratuito no Streamlit Community Cloud
1. Acesse [https://share.streamlit.io](https://share.streamlit.io) e faça login com sua conta do GitHub.
2. Clique em **New app**.
3. Selecione o repositório, branch `main` e o arquivo principal `app.py`.
4. Clique em **Deploy!**.

## 4. Migração Futura para Google Sheets (`st-gsheets-connection`)
1. Descomente `st-gsheets-connection>=0.0.4` no `requirements.txt`.
2. Compartilhe sua planilha com a conta de serviço ou use URL pública (somente leitura).
3. No painel do Streamlit Cloud (**Settings → Secrets**), adicione:
```toml
[connections.gsheets]
spreadsheet = "https://docs.google.com/spreadsheets/d/SEU_ID_DA_PLANILHA/edit"
```
4. No `app.py`, troque `USE_GSHEETS = False` por `USE_GSHEETS = True`.
