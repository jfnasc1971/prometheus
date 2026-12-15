"""Conexão estritamente somente leitura com PostgreSQL (compatível com 9.1)."""

from contextlib import contextmanager
import os
from pathlib import Path
from typing import Iterator, List

from dotenv import load_dotenv
import psycopg2
from psycopg2.extras import RealDictCursor


BASE_DIR = Path(__file__).resolve().parent
load_dotenv(BASE_DIR / ".env")


def get_target_schemas() -> List[str]:
    """Retorna a lista de schemas configurados em PGSCHEMAS (vazio = todos não-sistema)."""
    raw = os.getenv("PGSCHEMAS", "").strip()
    if not raw:
        return []
    return [s.strip() for s in raw.split(",") if s.strip()]


def get_readonly_connection():
    """Abre uma conexão PostgreSQL forçada em modo somente leitura no servidor."""
    database = os.getenv("PGDATABASE", "").strip()
    user = os.getenv("PGUSER", "").strip()

    if not database or not user:
        raise ValueError(
            "Preencha PGDATABASE e PGUSER no arquivo .env antes de conectar."
        )

    conn = psycopg2.connect(
        host=os.getenv("PGHOST", "localhost").strip(),
        port=int(os.getenv("PGPORT", "5432").strip()),
        dbname=database,
        user=user,
        password=os.getenv("PGPASSWORD", ""),
        application_name="sigct_modelo_dados_readonly",
        options="-c default_transaction_read_only=on",
    )
    conn.set_session(readonly=True, autocommit=False)
    return conn


@contextmanager
def readonly_cursor(dict_cursor: bool = True) -> Iterator:
    """Context manager que entrega um cursor somente leitura e encerra com rollback."""
    conn = get_readonly_connection()
    cursor_factory = RealDictCursor if dict_cursor else None
    try:
        with conn.cursor(cursor_factory=cursor_factory) as cur:
            yield cur
    finally:
        conn.rollback()
        conn.close()
