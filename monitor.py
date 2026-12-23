import requests
import re
import json
import os
from bs4 import BeautifulSoup
from urllib.parse import urljoin, urlparse

NEWS_URL = "https://www.wherewindsmeetgame.com/news/"
FILE = "codes.json"

headers = {
    "User-Agent": "Mozilla/5.0"
}

def get_page(url):
    response = requests.get(url, headers=headers, timeout=25)
    response.raise_for_status()
    return BeautifulSoup(response.text, "html.parser")

def main():
    webhook = os.getenv("DISCORD_WEBHOOK")

    if not webhook:
        raise RuntimeError("Discord webhook tidak ditemukan")

    print("Memeriksa berita resmi WWM...")

    soup = get_page(NEWS_URL)
    domain = urlparse(NEWS_URL).netloc

    pages = [NEWS_URL]

    for link in soup.find_all("a", href=True):
        url = urljoin(NEWS_URL, link["href"])

        if (
            urlparse(url).netloc == domain
            and url not in pages
            and "/news/" in url
            and url.rstrip("/") != NEWS_URL.rstrip("/")
        ):
            pages.append(url)

    pages = pages[:31]

    print("Jumlah halaman diperiksa:", len(pages))

    found = set()

    
    pattern = re.compile(
        r"\b[A-Z0-9]{8,16}\b"
    )

    for url in pages:
        try:
            page = get_page(url)
            content = page.get_text(" ", strip=True)

            matches = pattern.findall(content)

            for code in matches:
                if any(char.isdigit() for char in code) and any(char.isalpha() for char in code):
                    found.add(code.upper())

            print("Checked:", url)

        except Exception as error:
            print("Failed:", url, error)
    try:
        with open(FILE, "r", encoding="utf-8") as file:
            old = json.load(file)
    except (FileNotFoundError, json.JSONDecodeError):
        old = {"codes": []}

    previous = set(old.get("codes", []))
    new_codes = found - previous

    for code in sorted(new_codes):
        print("NEW WWM CODE:", code)

    if new_codes:
        message = (
            "🎁 **WWM REDEEM CODE TERBARU!**\n\n"
            + "\n".join(
                f"🎟️ `{code}`" for code in sorted(new_codes)
            )
        )

        response = requests.post(
            webhook,
            json={"content": message},
            timeout=20
        )
        response.raise_for_status()

        print("Discord notification sent!")

    old["codes"] = sorted(previous | found)

    with open(FILE, "w", encoding="utf-8") as file:
        json.dump(old, file, indent=2)

    print("Monitoring complete.")
    print("New codes:", len(new_codes))

if __name__ == "__main__":
    main()
