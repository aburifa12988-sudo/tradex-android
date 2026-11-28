"""Local PC token exchange. Never upload credentials or put the secret in the APK."""
import getpass, hashlib, json, urllib.parse, urllib.request, urllib.error, webbrowser

def main():
    key=input('Paid Kite API key: ').strip()
    secret=getpass.getpass('API secret (hidden): ').strip()
    if not key or not secret: raise SystemExit('Both credentials are required.')
    url='https://kite.zerodha.com/connect/login?'+urllib.parse.urlencode({'v':3,'api_key':key})
    print('Sign in on the official Kite page. Your registered redirect URL may show a connection error; its address bar can still contain the request_token.')
    webbrowser.open(url)
    print('Official login URL:',url)
    raw=getpass.getpass('Paste just the request_token, or the full redirected URL (hidden): ').strip()
    if '://' in raw:
        query=urllib.parse.parse_qs(urllib.parse.urlsplit(raw).query)
        raw=query.get('request_token',[''])[0]
    if not raw or not raw.isalnum(): raise SystemExit('No valid request_token found; repeat official login.')
    checksum=hashlib.sha256((key+raw+secret).encode()).hexdigest()
    req=urllib.request.Request('https://api.kite.trade/session/token',data=urllib.parse.urlencode({'api_key':key,'request_token':raw,'checksum':checksum}).encode(),headers={'X-Kite-Version':'3','Content-Type':'application/x-www-form-urlencoded'})
    try:
        with urllib.request.urlopen(req,timeout=30) as response: data=json.load(response)
        if data.get('status')!='success': raise ValueError()
        print('Your client ID:',data['data']['user_id'])
        print('Daily access token (private; paste into your phone):',data['data']['access_token'])
        print('Close this window after copying. No credentials are saved to files.')
    except urllib.error.HTTPError as e: print('Kite rejected token exchange (HTTP %d). Start a fresh login and check the credentials.'%e.code)
    except Exception: print('Token exchange failed. Check your network and retry with a fresh request token.')
if __name__=='__main__': main()
