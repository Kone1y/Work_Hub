from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from scraper.fetcher import fetch_page, parse_html
from scraper.extractor import extract_by_css, extract_tables, extract_fulltext

app = FastAPI(title="WorkHub Scraper Service")


class ScrapeRequest(BaseModel):
    url: str
    mode: str = "fulltext"
    rule: str = ""


@app.post("/scraper/fetch")
async def fetch(request: ScrapeRequest):
    try:
        html = await fetch_page(request.url)
        soup = parse_html(html)

        if request.mode == "css":
            return {"data": extract_by_css(soup, request.rule)}
        elif request.mode == "table":
            return {"data": extract_tables(soup)}
        else:
            return {"data": {"text": extract_fulltext(soup)}}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/scraper/health")
async def health():
    return {"status": "ok"}
