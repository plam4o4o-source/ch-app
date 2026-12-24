function artBlagoveshtenie(){
  let s=`<defs>${grain(35)}<linearGradient id="bl1" x2="0" y2="1"><stop offset="0" stop-color="#8fc7ea"/><stop offset=".22" stop-color="#bfe0f2"/><stop offset=".4" stop-color="#fbe3dc"/><stop offset=".52" stop-color="#fdf1ea"/><stop offset="1" stop-color="#e3eef6"/></linearGradient>
  <radialGradient id="bl2"><stop offset="0" stop-color="#fffdf0" stop-opacity=".95"/><stop offset=".55" stop-color="#fff3cf" stop-opacity=".5"/><stop offset="1" stop-color="#fff3cf" stop-opacity="0"/></radialGradient>
  <radialGradient id="bl3" cx=".42" cy=".36" r=".72"><stop offset="0" stop-color="#fffef6"/><stop offset=".7" stop-color="#fff2c4"/><stop offset="1" stop-color="#ffdf8e"/></radialGradient>
  <linearGradient id="bl4" x2="1" y2="1"><stop offset="0" stop-color="#4f7fd0"/><stop offset=".5" stop-color="#23408c"/><stop offset="1" stop-color="#101f4e"/></linearGradient>
  <linearGradient id="bl5" x2="1" y2="0"><stop offset="0" stop-color="#16295f"/><stop offset="1" stop-color="#3f68b8"/></linearGradient>
  <linearGradient id="bl6" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#e2d8d6"/></linearGradient>
  <linearGradient id="bl7" x2="0" y2="1"><stop offset="0" stop-color="#e2673a"/><stop offset="1" stop-color="#a03018"/></linearGradient>
  <linearGradient id="bl8" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#ffffff" stop-opacity="0"/></linearGradient>
  <linearGradient id="bl9" x2="0" y2="1"><stop offset="0" stop-color="#2f5aa8"/><stop offset="1" stop-color="#142a66"/></linearGradient></defs>
  <rect width="540" height="960" fill="url(#bl1)"/>`;
  const cx=258,cy=226;
  // слънчев диск — медальонът
  s+=`<circle cx="${cx}" cy="${cy}" r="228" fill="url(#bl2)"/>`;
  let ry='';for(let i=0;i<36;i++){const a=i*10*D,q=i%2?146:158;ry+=`M${P(cx+129*Math.cos(a-.035))} ${P(cy+129*Math.sin(a-.035))}L${P(cx+q*Math.cos(a))} ${P(cy+q*Math.sin(a))}L${P(cx+129*Math.cos(a+.035))} ${P(cy+129*Math.sin(a+.035))}Z`;}
  s+=`<path d="${ry}" fill="#f4bb4a" opacity=".85"/><circle cx="${cx}" cy="${cy}" r="120" fill="url(#bl3)"/><circle cx="${cx}" cy="${cy}" r="120" fill="none" stroke="#efae3a" stroke-width="3"/><circle cx="${cx}" cy="${cy}" r="112" fill="none" stroke="#efae3a" stroke-width="1.300"/>`;
  s+=initialSlot({x:cx,y:cy+36,size:140,fill:'url(#bl9)'})+dateSlot({x:cx,y:cy+70,size:10.5,spacing:3,fill:'#8a4a14'});
  // облаци
  const cl=(x,y,k,o)=>`<path d="M${x-70*k} ${y}C${x-92*k} ${y} ${x-92*k} ${y-26*k} ${x-68*k} ${y-26*k}C${x-66*k} ${y-50*k} ${x-32*k} ${y-54*k} ${x-22*k} ${y-36*k}C${x-8*k} ${y-60*k} ${x+34*k} ${y-54*k} ${x+34*k} ${y-26*k}C${x+58*k} ${y-34*k} ${x+82*k} ${y-2*k} ${x+58*k} ${y}Z" fill="url(#bl8)" opacity="${o}"/>`.replace(/\d+\.\d{3,}/g,v=>P(+v));
  s+=cl(74,176,.9,.95)+cl(478,150,.75,.9)+cl(40,300,.8,.8)+cl(500,452,1,.7);
  // цъфнала клонка
  s+=`<path d="M-10 462C60 444 120 428 176 396C216 374 244 372 292 380M66 442C82 420 88 402 86 376M130 420C156 424 176 432 204 430M196 386C206 366 222 354 244 348" stroke="#5a3826" stroke-width="7" fill="none" stroke-linecap="round"/><path d="M-10 462C60 444 120 428 176 396C216 374 244 372 292 380" stroke="#a5744e" stroke-width="2" fill="none" stroke-linecap="round" transform="translate(0 -2)"/>`;
  const fl=(x,y,q,a)=>{let o=`<g transform="translate(${x} ${y}) rotate(${a}) scale(${q})">`;for(let k=0;k<5;k++)o+=`<path d="M0 0C-9-5-11-17-4-20Q0-17 4-20C11-17 9-5 0 0Z" fill="${k%2?'#fff':'#ffeef2'}" stroke="#f0a8bd" stroke-width=".900" transform="rotate(${k*72})"/>`;for(let k=0;k<6;k++)o+=`<path d="M0 0V-8" stroke="#d8587c" stroke-width="1" transform="rotate(${k*60+20})"/><circle cy="-8.500" r="1.300" fill="#f2b13a" transform="rotate(${k*60+20})"/>`;return o+`<circle r="2.400" fill="#d8587c"/></g>`;};
  const bud=(x,y,a)=>`<g transform="translate(${x} ${y}) rotate(${a})"><path d="M0 0C-7-4-6-14 0-17C6-14 7-4 0 0Z" fill="#f7a8c0"/><path d="M0 0C-3-4-2-12 0-17C2-12 3-4 0 0Z" fill="#fff" opacity=".5"/><path d="M-4-2Q0-7 4-2L0 3Z" fill="#6f9a4a"/></g>`;
  const lf=(x,y,a,l)=>`<path d="${leaf(l,l*.24)}" fill="#8cbf62" stroke="#5a8f3e" stroke-width=".800" transform="translate(${x} ${y}) rotate(${a})"/>`;
  s+=lf(40,448,-50,26)+lf(150,410,60,26)+lf(236,374,-60,24)+lf(100,432,70,24)+lf(286,380,20,24)+lf(204,430,20,22)+lf(86,378,-100,20);
  s+=bud(292,380,70)+bud(246,348,40)+bud(86,374,-10)+bud(206,430,80)+bud(20,452,-30);
  s+=fl(30,444,.95,10)+fl(74,420,1.05,40)+fl(116,432,1.1,-14)+fl(98,396,.85,20)+fl(166,402,1.15,30)+fl(170,430,.9,-20)+fl(214,376,1.05,8)+fl(256,376,.95,-30)+fl(224,354,.85,24);
  // лястовицата
  const sw=(x,y,k,a,m)=>`<g transform="translate(${x} ${y}) rotate(${a}) scale(${m*k} ${k})">
    <path d="M-14-10C-26-46-20-96 8-134C16-104 22-60 16-8Z" fill="url(#bl5)"/><path d="M-8-22C-12-56-6-92 8-122M4-20C4-50 8-80 10-104" stroke="#6f93d8" stroke-width="1.600" fill="none" opacity=".6"/>
    <path d="M44 0C74-10 108-22 150-26C118-12 88 0 58 12ZM46 6C74 14 104 28 138 50C104 40 74 28 46 16Z" fill="#142550"/>
    <path d="M-66-4C-60-18-40-22-22-18C10-14 40-6 62 4C68 8 66 14 58 14C40 18 14 26-14 22C-40 20-60 10-66-4Z" fill="url(#bl6)"/>
    <path d="M-66-6C-62-22-42-26-22-20C12-16 44-6 66 6C44 10 16 4-6 0C-26-4-46-4-54-2Z" fill="url(#bl4)"/>
    <path d="M-66-5C-64 2-58 8-48 12C-38 14-32 8-34 2C-42-4-56-5-66-5Z" fill="url(#bl7)"/><path d="M-50 12C-42 18-32 18-26 12C-28 6-32 3-35 2C-34 8-40 13-50 12Z" fill="#1b2f6a"/>
    <path d="M-65-8L-82-3L-64 0Z" fill="#15193a"/><circle cx="-54" cy="-10" r="3.200" fill="#0b1030"/><circle cx="-55" cy="-11" r="1.100" fill="#fff"/>
    <path d="M-20-12C-4-60 34-104 92-134C86-108 80-96 70-84L78-84C70-68 62-60 54-52L60-50C52-38 44-30 38-26L42-22C34-8 14 2-4 2C-14 0-20-4-20-12Z" fill="url(#bl4)"/><path d="M-2-14C14-52 42-88 82-120M10-12C26-40 46-62 68-82M20-10C32-28 42-38 54-50" stroke="#86a8e6" stroke-width="1.800" fill="none" opacity=".65" stroke-linecap="round"/><path d="M-14-10C-2-20 14-24 26-20" stroke="#86a8e6" stroke-width="2" fill="none" opacity=".6" stroke-linecap="round"/></g>`;
  s+=sw(384,394,.92,12,1);
  // ято в далечината
  const far=(x,y,k,a)=>`<path d="M0 0C-6-10-18-16-32-16C-22-10-14-4-10 2C-22 8-26 18-26 26C-16 14-6 8 2 6L14 16L10 4L22 2Z" fill="#23408c" transform="translate(${x} ${y}) rotate(${a}) scale(${k})"/>`;
  s+=far(446,214,.95,30)+far(478,262,.7,24)+far(430,98,.6,40)+far(84,108,.7,20)+far(122,88,.5,28);
  // венчелистчета
  [[330,440,20],[60,350,50],[150,350,-30],[322,404,70],[250,440,-50]].forEach(([x,y,a])=>s+=`<ellipse cx="${x}" cy="${y}" rx="3.600" ry="6.500" fill="#ffd9e3" stroke="#f0a8bd" stroke-width=".700" transform="rotate(${a} ${x} ${y})"/>`);
  return s+grainRect(35,.09)+bands(["b.....b...",".b...b..p.","..b.b..ppp","b..b..b.p.",".b...b....","..b.b....."],{b:'#2a4a98',p:'#e2738f'},4);
}
card({
  id: 'blagoveshtenie', art: artBlagoveshtenie, top: 488,
  colors: { ink: '#2d3e5e', title: '#1c3576', accent: '#ab3355', muted: '#4d5d78', line: 'rgba(42,74,152,.26)', head: '#1f3f86', seal: '#1c3576', panel: 'rgba(255,255,255,.55)', leaf: '#ffdf8e' },
  demo: { h: 'Честито<br>Благовещение!', w: 'Нека лястовиците донесат на прага ви само благи вести, здраве и пролет в душата!', l: 'На 25 март, Благовец, долитат лястовиците и кукувиците и носят вестта, че зимата си е отишла. Празнуват Благовеста, Благой, Блага.' },
});
