"""Integration against the currently published web client. No authentication or remote computer."""
import os, pathlib
from playwright.sync_api import sync_playwright
keys=(pathlib.Path(__file__).resolve().parents[1]/"assets"/"keys.js").read_text()
with sync_playwright() as p:
    b=p.chromium.launch(executable_path=os.getenv('CHROME') or None,
        args=['--enable-unsafe-swiftshader'],proxy={'server':os.environ['HTTPS_PROXY']} if os.getenv('HTTPS_PROXY') else None)
    page=b.new_page(has_touch=True,is_mobile=True,user_agent='Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/143.0.7499.40 Safari/537.36',viewport={'width':1200,'height':740},locale='ru-RU')
    page.goto('https://rustdesk.com/web/',timeout=80000,wait_until='domcontentloaded')
    page.wait_for_function("typeof window.setByName === 'function' && document.querySelector('flutter-view') !== null",timeout=60000)
    page.wait_for_timeout(1800)
    print(page.evaluate('[location.href,window.isMobile(),document.title]'))
    assert page.evaluate(keys)
    page.context.set_offline(True)
    results=page.evaluate("""() => {
      const d=window.deskKeysV1;
      if (d.ready()) throw Error('no session');
      const r=setByName('session_add_sync',JSON.stringify({id:'offline-test'}));
      if (r) throw Error(r);
      const s=window.curConn, packets=[];
      s.sendMessage=x=>{if(x.key_event)packets.push([x.key_event.chr,x.key_event.down])};
      s._peerInfo={platform:'Windows'};
      setByName('enter_or_leave',true);
      if(!d.ready()) throw Error('not ready');
      const out={};
      function check(label,ids,expected) {
        packets.length=0;
        for(const id of ids)d.key(id,true,0,0,false);
        for(const id of ids.slice().reverse())d.key(id,false,0,0,false);
        const actual=packets.map(([n,b])=>b?n:-n);
        if(actual.length!==2*ids.length || actual.some(n=>!n))throw Error(label+JSON.stringify(actual));
        if(expected && JSON.stringify(actual)!==JSON.stringify(expected))throw Error(label+JSON.stringify(actual));
        out[label]=actual;
      }
      check('Alt+Tab',[226,43],[56,15,-15,-56]);
      check('Alt+Shift+Tab',[226,225,43]);
      check('Ctrl+C',[224,6],[29,46,-46,-29]);
      check('Ctrl+V',[224,25]);
      check('Win+Tab',[227,43]);
      check('Ctrl+Shift+Esc',[224,225,41]);
      check('Alt+F4',[226,61]);
      check('Ctrl+Alt+T',[224,226,23]);
      check('Ctrl+Tab',[224,43]);
      check('Win+D',[227,7]);
      check('Win+R',[227,21]);
      packets.length=0;
      d.key(65,true,0,0,true); d.key(65,false,0,0,true);
      if(JSON.stringify(packets)!==JSON.stringify([[56,true],[15,true],[15,false],[56,false]])) throw Error('F8');
      packets.length=0;
      d.key(226,true,0,0,false); d.key(43,true,0,4,false);
      window.dispatchEvent(new Event('blur'));
      if(JSON.stringify(packets)!==JSON.stringify([[56,true],[15,true],[15,false],[56,false]])) throw Error('blur');
      packets.length=0;
      d.key(226,true,0,4,false);
      for(let i=0;i<3;i++){d.key(43,true,0,4,false);d.key(43,false,0,4,false);}
      d.key(226,false,0,0,false);
      if(packets.map(([n,b])=>b?n:-n).join(',')!=='56,15,-15,15,-15,15,-15,-56')throw Error('cycling');
      packets.length=0;
      d.key(43,true,0,4,false);d.key(43,false,0,0,false);
      if(packets.map(([n,b])=>b?n:-n).join(',')!=='56,15,-15,-56')throw Error('missing modifier');
      packets.length=0;
      d.key(225,true,0,2,true);d.key(65,true,0,2,true);d.key(65,false,0,2,true);d.key(225,false,0,0,true);
      if(packets.map(([n,b])=>b?n:-n).join(',')!=='42,56,15,-15,-56,-42')throw Error('Shift+F8');
      packets.length=0;
      d.key(66,true,0,0,true);d.key(66,false,0,0,true);
      if(packets.map(([n,b])=>b?n:-n).join(',')!=='57435,15,-15,-57435')throw Error('F9');
      s._peerInfo.platform='Linux'; check('Linux Alt+Tab',[226,43]);
      s._peerInfo.platform='Mac OS'; check('Mac Cmd+Tab',[227,43]);
      s._serverPerms.keyboardEnabled=false;
      if(d.chord([226,43])||d.ready())throw Error('read only');
      s._serverPerms.keyboardEnabled=true;
      s._options['view-only']=true;
      if(d.ready()) throw Error('view only');
      return out;
    }""")
    print(results)
    b.close()
