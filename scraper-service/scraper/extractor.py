from bs4 import BeautifulSoup
import re


def extract_by_css(soup: BeautifulSoup, selector: str) -> list[dict]:
    elements = soup.select(selector)
    results = []
    for el in elements:
        results.append({
            "text": el.get_text(strip=True),
            "html": str(el),
            "attrs": dict(el.attrs) if el.attrs else {},
        })
    return results


def extract_tables(soup: BeautifulSoup) -> list[dict]:
    tables = soup.find_all("table")
    results = []
    for table in tables:
        rows = []
        headers = []
        header_row = table.find("thead")
        if header_row:
            headers = [th.get_text(strip=True) for th in header_row.find_all(["th", "td"])]
        tbody = table.find("tbody")
        if tbody:
            for tr in tbody.find_all("tr"):
                cells = [td.get_text(strip=True) for td in tr.find_all(["td", "th"])]
                rows.append(cells)
        results.append({"headers": headers, "rows": rows})
    return results


def extract_fulltext(soup: BeautifulSoup) -> str:
    for tag in soup(["script", "style", "nav", "footer", "header", "aside"]):
        tag.decompose()
    main = (soup.find("main") or
            soup.find("article") or
            soup.find(class_=re.compile(r"content|article|post", re.I)))
    if main:
        return main.get_text(separator="\n", strip=True)
    return soup.body.get_text(separator="\n", strip=True) if soup.body else ""
