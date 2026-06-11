import httpx
from bs4 import BeautifulSoup
import asyncio


async def fetch_page(url: str, timeout: int = 15) -> str:
    async with httpx.AsyncClient(follow_redirects=True, timeout=timeout) as client:
        resp = await client.get(url, headers={
            "User-Agent": "Mozilla/5.0 (compatible; WorkHub-Scraper/1.0)"
        })
        resp.raise_for_status()
        return resp.text


def parse_html(html: str) -> BeautifulSoup:
    return BeautifulSoup(html, "lxml")
