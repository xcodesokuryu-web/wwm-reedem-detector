import requests
import re
import json
from bs4 import BeautifulSoup
from urllib.parse import urljoin, urlparse

BASE = "https://www.wherewindsmeetgame.com/"
FILE = "codes.json"

headers = {
    "User-Agent": "Mozilla/5.0"
}

def get_page(url):
    response = requests.get(url, headers=headers, timeout=25)
    response.raise_for_status()
    return BeautifulSoup(response.text, "html.parser")

def main():
    pages = [BASE]

    soup = get_page(BASE)

    for link in soup.find_all("a", href=True):
        href = urljoin(BASE, link["href"])
        label = link.get_text(" ", strip=True).lower()

        if (
            urlparse(href).netloc == urlparse(BASE).netloc
            and ("news" in label or "news" in href.lower())
        ):
            if href not in pages:
                pages.append(href)

    found = set()

    pattern = re.compile(
        r"(?:redeem(?:\s+code)?|exchange\s+code|gift\s+code)"
        r"[\s\S]{0,120}?\b([A-Z0-9]{6,20})\b",
        re.IGNORECASE
    )

    for url in pages:
        try:
            page = get_page(url)
            content = page.get_text(" ", strip=True)

            for match in pattern.findall(content):
                found.add(match.upper())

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
        import os

        webhook = os.getenv("DISCORD_WEBHOOK")

        if not webhook:
            raise RuntimeError("Discord webhook belum terhubung!")

        message = (
            "🎁 **WWM REDEEM CODE TERBARU!**\n\n"
            + "\n".join(f"🎟️ `{code}`" for code in sorted(new_codes))
            + "\n\n⚠️ Segera klaim sebelum kedaluwarsa!"
        )

        response = requests.post(
            webhook,
            json={"content": message},
            timeout=20
        )
        response.raise_for_status()

        print("Discord notification sent!")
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
