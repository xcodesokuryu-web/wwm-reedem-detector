import requests

URL = "https://www.wherewindsmeetgame.com/"

try:
    response = requests.get(URL, timeout=20)
    response.raise_for_status()
    print("WWM monitor aktif!")
    print("Website berhasil diperiksa.")
except Exception as e:
    print("Gagal memeriksa WWM:", e)
    raise
