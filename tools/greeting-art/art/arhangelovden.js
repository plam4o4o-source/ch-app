function artArhangel(){
  let s=`<defs>${grain(55)}<radialGradient id="ar1" cx=".5" cy=".24" r=".86"><stop offset="0" stop-color="#8d6cc4"/><stop offset=".38" stop-color="#4d3390"/><stop offset="1" stop-color="#1b1140"/></radialGradient>
  <radialGradient id="ar2"><stop offset="0" stop-color="#fff6d0" stop-opacity=".95"/><stop offset=".45" stop-color="#ffe29a" stop-opacity=".45"/><stop offset="1" stop-color="#ffe29a" stop-opacity="0"/></radialGradient>
  <linearGradient id="ar3" x2="1"><stop offset="0" stop-color="#ffffff"/><stop offset=".55" stop-color="#f1ecfb"/><stop offset="1" stop-color="#b4a2dd"/></linearGradient>
  <linearGradient id="ar4" x2="1"><stop offset="0" stop-color="#fffdf3"/><stop offset=".6" stop-color="#fbeecb"/><stop offset="1" stop-color="#d9b872"/></linearGradient>
  <linearGradient id="ar5" x2="1"><stop offset="0" stop-color="#fff3c4"/><stop offset=".6" stop-color="#f0c768"/><stop offset="1" stop-color="#b9812a"/></linearGradient>
  <linearGradient id="ar6" x2="0" y2="1"><stop offset="0" stop-color="#fff3c4"/><stop offset=".5" stop-color="#f0c768"/><stop offset="1" stop-color="#b9812a"/></linearGradient>
  <radialGradient id="ar7"><stop offset="0" stop-color="#fffdf0"/><stop offset=".7" stop-color="#fff0c4"/><stop offset="1" stop-color="#fbdc92"/></radialGradient>
  <radialGradient id="ar8" cx=".42" cy=".26" r=".85"><stop offset="0" stop-color="#fbdc9c"/><stop offset=".5" stop-color="#dd9f50"/><stop offset="1" stop-color="#8a4c1c"/></radialGradient>
  <linearGradient id="ar9" x2="0" y2="1"><stop offset="0" stop-color="#c4683a"/><stop offset="1" stop-color="#6d2c18"/></linearGradient><linearGradient id="ara" x2="0" y2="1"><stop offset="0" stop-color="#1b1140" stop-opacity=".7"/><stop offset=".5" stop-color="#1b1140" stop-opacity=".5"/><stop offset="1" stop-color="#1b1140" stop-opacity="0"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#ar1)"/>`;
  const cx=270,cy=232,r=rnd(8);
  s+=`<circle cx="${cx}" cy="${cy}" r="270" fill="url(#ar2)" opacity=".75"/>`;
  for(let i=0;i<24;i++)s+=`<path d="M${i%2?-7:-11} -80H${i%2?7:11}L0 -${i%2?260:360}Z" fill="#fff0c0" opacity="${i%2?.14:.2}" transform="translate(${cx} ${cy}) rotate(${i*15})"/>`;
  s+=`<rect width="540" height="140" fill="url(#ara)"/>`;
  // крилата: четири реда пера
  const fea=(l,w)=>`M0 ${P(-w*.35)}C${P(l*.3)} ${-w} ${P(l*.75)} ${-w} ${P(l*.96)} ${P(-w*.35)}Q${P(l*1.03)} 0 ${P(l*.94)} ${P(w*.4)}C${P(l*.7)} ${P(w*.95)} ${P(l*.3)} ${P(w*.8)} 0 ${P(w*.35)}Z`;
  const wing=()=>{let o='';
    // дълги махови пера: от върха надолу
    const row=(n,f)=>{for(let i=0;i<n;i++)o+=f(i/(n-1),i);};
    const F=(x,y,a,l,w,g,st)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${P(a)})"><path d="${fea(l,w)}" fill="url(#${g})" stroke="${st}" stroke-width="1.300"/><path d="M4 0H${P(l*.86)}" stroke="${st}" stroke-width="1.300" opacity=".75"/><path d="M${P(l*.55)} ${P(w*.2)}L${P(l*.64)} ${P(w*.62)}M${P(l*.7)} ${P(w*.15)}L${P(l*.78)} ${P(w*.52)}" stroke="${st}" stroke-width="1" opacity=".5"/></g>`;
    const A=t=>{const u=1-t;return [u*u*52+2*u*t*96+t*t*184,u*u*44+2*u*t*-86+t*t*-104];};
    row(13,t=>{const q=1-t,[x,y]=A(1-t*.98);return F(x*.94,y*.94,-58+t*146,128-Math.abs(t-.35)*36-t*22,14.500,'ar3','#8570b8');});
    row(11,t=>{const [x,y]=A(.94-t*.9);return F(x*.9,y*.9+3,-44+t*136,88-t*14,13,'ar3','#9a87c8');});
    row(10,t=>{const [x,y]=A(.9-t*.86);return F(x*.88,y*.88+4,-32+t*126,56-t*6,11.500,'ar4','#c0a066');});
    row(9,t=>{const [x,y]=A(.92-t*.9);return F(x*.9,y*.9+3,-16+t*112,32,9.500,'ar5','#a87726');});
    const pts=[0,.2,.4,.6,.8,1].map(t=>{const[x,y]=A(t);return P(x*.92)+' '+P(y*.92);});
    o+=`<path d="M${pts.join('L')}" stroke="#b9812a" stroke-width="13" fill="none" stroke-linecap="round" stroke-linejoin="round"/><path d="M${pts.join('L')}" stroke="url(#ar6)" stroke-width="9.500" fill="none" stroke-linecap="round" stroke-linejoin="round"/>`;
    return o;};
  s+=`<g transform="translate(${cx} ${cy+8})">${wing()}</g><g transform="translate(${cx} ${cy+8}) scale(-1 1)">${wing()}</g>`;
  // светлият медальон
  s+=`<circle cx="${cx}" cy="${cy}" r="116" fill="url(#ar2)" opacity=".8"/><circle cx="${cx+2}" cy="${cy+6}" r="94" fill="#1b1140" opacity=".3"/><circle cx="${cx}" cy="${cy}" r="93" fill="url(#ar6)" stroke="#8a5a14" stroke-width="1.600"/><circle cx="${cx}" cy="${cy}" r="82" fill="url(#ar7)" stroke="#a87726" stroke-width="1.600"/>`;
  for(let i=0;i<24;i++)s+=`<path d="M0 -84.500L3 -88L0 -91.500L-3 -88Z" fill="${i%2?'#7d57b8':'#fffbe6'}" transform="translate(${cx} ${cy}) rotate(${i*15})"/>`;
  s+=`<circle cx="${cx}" cy="${cy}" r="76" fill="none" stroke="#d9a94a" stroke-width="1.200" stroke-dasharray="2 4"/>`;
  s+=`${initialSlot({x:270,y:264,size:124,fill:'#5a3799'})}${dateSlot({x:270,y:289,size:9.5,spacing:2.2,fill:'#6a4aa6'})}`;
  // Рангеловият хляб и паницата с вино
  s+=`<ellipse cx="270" cy="462" rx="150" ry="13" fill="#0f0828" opacity=".5"/>`;
  s+=`<path d="M152 420C150 448 196 464 270 464C344 464 390 448 388 420C386 392 334 376 270 376C206 376 154 392 152 420Z" fill="url(#ar8)"/>`;
  for(let i=0;i<26;i++){const a=i*360/26*D,x=270+102*Math.cos(a),y=413+31*Math.sin(a);s+=`<ellipse cx="${P(x)}" cy="${P(y)}" rx="11.500" ry="7.600" fill="${Math.sin(a)>0?'#ecb865':'#dda354'}" stroke="#8a4c1c" stroke-width="1.100"/>`;}
  s+=`<ellipse cx="270" cy="411" rx="88" ry="24" fill="#eebd70" stroke="#8a4c1c" stroke-width="1.100"/><path d="M190 406.500C220 403 320 403 350 406.500V415.500C320 419 220 419 190 415.500ZM262 388H278C281 398 281 424 278 434H262C259 424 259 398 262 388Z" fill="#d9974a" stroke="#8a4c1c" stroke-width="1.200"/><path d="M196 408.500C224 405.500 316 405.500 344 408.500M265.500 391C263.500 401 263.500 421 265.500 431" stroke="#fff0c4" stroke-width="1.800" fill="none" opacity=".8" stroke-linecap="round"/>`;
  const wg=(x,y,f)=>`<g transform="translate(${x} ${y}) scale(${f} 1)" fill="#f8d798" stroke="#8a4c1c" stroke-width="1"><path d="M0 6C4 -4 16 -9 34 -8C32 -3 28 -1 24 0C26 2 20 5 16 5C16 8 6 9 0 6Z"/><path d="M10 1C16 -3 24 -4 30 -5M9 4C14 2 18 1 22 0" fill="none"/></g>`;
  s+=wg(288,398,1)+wg(252,398,-1)+wg(288,424,1)+wg(252,424,-1);
  const cndl=(x,h)=>`<circle cx="${x}" cy="${452-h}" r="46" fill="url(#ar2)" opacity=".8"/><ellipse cx="${x}" cy="456" rx="24" ry="6" fill="url(#ar6)" stroke="#8a5a14" stroke-width="1.200"/><path d="M${x-7} ${464-h}Q${x} ${461-h} ${x+7} ${464-h}V453Q${x} 457 ${x-7} 453Z" fill="url(#ar4)"/><path d="M${x} ${464-h}V${457-h}" stroke="#4a2812" stroke-width="1.800"/><path d="M${x} ${428-h}C${x+10} ${443-h} ${x+12} ${452-h} ${x} ${463-h}C${x-12} ${452-h} ${x-10} ${443-h} ${x} ${428-h}Z" fill="#ffc23f"/><path d="M${x} ${441-h}C${x+5} ${449-h} ${x+5} ${455-h} ${x} ${461-h}C${x-5} ${455-h} ${x-5} ${449-h} ${x} ${441-h}Z" fill="#fffbe0"/>`;
  s+=cndl(116,58)+cndl(424,58);
  for(let i=0;i<26;i++){const x=20+r()*500,y=80+r()*360;if(Math.hypot(x-cx,y-cy)<215&&y<330)continue;s+=`<circle cx="${P(x)}" cy="${P(y)}" r="${P(.8+r()*1.500)}" fill="#ffe9b0" opacity="${P(.4+r()*.5)}"/>`;}
  s+=sparkle(52,96,8,'#ffe9b0',.85)+sparkle(490,98,8,'#ffe9b0',.85)+sparkle(38,392,7,'#ffe9b0',.7)+sparkle(502,396,7,'#ffe9b0',.7);
  return s+grainRect(55)+bands(["a.........a.","aaa..b..aaa.",".aaaa.aaaa..","..aaabaaa...","....aba.....",".....b......"],{a:'#f0e8ff',b:'#f0c768'});
}
card({
  id: 'arhangelovden', art: artArhangel, top: 494,
  colors: { ink: '#ece4fa', title: '#fff6e0', accent: '#f4cd74', muted: '#cfc2ea', line: 'rgba(244,205,116,.38)', head: '#fff2cc', seal: '#f0c768', panel: 'rgba(0,0,0,.16)', leaf: '#34206e' },
  demo: { h: 'Честит<br>Архангеловден!', to: 'За Ангел и Михаела', w: 'Нека светли крила пазят вас и дома ви във всеки ден!', l: 'На празника се меси Рангелов хляб. Най-възрастният го разчупва на кръст, поливат го с вино и наричат за здраве и берекет.' },
});
