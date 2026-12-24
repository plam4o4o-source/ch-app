(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const ringShade=(cx,cy,R,c,o)=>[34,24,14].map(w=>`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="${c}" stroke-width="${w}" opacity="${o}"/>`).join('');
const petal=(w,h)=>`M0 0C${-w} ${P(-h*.2)} ${P(-w*1.1)} ${-h} 0 ${-h}C${P(w*1.1)} ${-h} ${w} ${P(-h*.2)} 0 0Z`;
// роза с r≈30: g1…g3 — преливки отвън навътре, ln — линия между листчетата
function rose(g1,g2,g3,ln,core){
  let s='';const ring=(n,w,h,g,off)=>{for(let k=0;k<n;k++)s+=`<path d="${petal(w,h)}" fill="${g}" transform="rotate(${P(off+k*360/n)})"/>`;};
  ring(5,20,31,g1,8);ring(5,16,24,g2,44);ring(4,12,17,g3,20);
  return `<g stroke="${ln}" stroke-width=".8" stroke-opacity=".55">${s}</g>`+`<circle r="8.5" fill="${core}"/><path d="M-8 1C-8-9 7-10 8 0C8 8-4 9-5 2C-5-4 4-5 4 0C4 3-1 4-1 1" fill="none" stroke="${ln}" stroke-width="1.5" stroke-linecap="round"/><path d="M-14 4C-13 14 2 18 10 11M14-4C13-13 2-17-7-13" fill="none" stroke="${ln}" stroke-width="1.2" stroke-opacity=".7" stroke-linecap="round"/>`;
}
const bud=(c1,c2,gr)=>`<path d="M0 2V22" stroke="${gr}" stroke-width="2.4" stroke-linecap="round"/><path d="M0-24C-13-14-13 2 0 5C13 2 13-14 0-24Z" fill="${c1}"/><path d="M0-24C5-14 5-6-6 4C12 6 14-12 0-24Z" fill="${c2}"/><path d="M0 7C-9 5-12-4-12-12C-7-8-4-4 0-2C4-4 7-8 12-12C12-4 9 5 0 7Z" fill="${gr}"/>`;
const N_rosette=["..aa.aa.....",".a.aaa.a....","aa.aba.aa.b.",".aabbbaa.bbb","aa.aba.aa.b.",".a.aaa.a....","..aa.aa....."];
// Венец от рози — нежен руменец, червени, розови и кремави рози
function artRoses(){
  let s=`<defs>${grain(21)}${rgAt('roA',.5,.28,.85,[0,'#fffaf5'],[.5,'#fbe3df'],[1,'#f1c3c6'])}${rg('roB',[0,'#fff',.95],[1,'#fff',0])}${lg('roC',[0,'#c7284f'],[1,'#7c0d2d'])}
  ${rgAt('roR1',.5,1,1,[0,'#8e1236'],[.6,'#c92b4f'],[1,'#ea5f7c'])}${rgAt('roR2',.5,1,1,[0,'#7c0d2d'],[.7,'#b81f44'],[1,'#dc4a6c'])}${rgAt('roR3',.5,1,1,[0,'#6a0a26'],[1,'#c9335a'])}
  ${rgAt('roP1',.5,1,1,[0,'#e0708e'],[.6,'#f4a3b5'],[1,'#ffd2da'])}${rgAt('roP2',.5,1,1,[0,'#d4587c'],[.7,'#ee8fa6'],[1,'#fbbfca'])}${rgAt('roP3',.5,1,1,[0,'#c0406a'],[1,'#ea86a0'])}
  ${rgAt('roC1',.5,1,1,[0,'#f0c79a'],[.6,'#fbe6cb'],[1,'#fffaf0'])}${rgAt('roC2',.5,1,1,[0,'#e8b683'],[.7,'#f8dcb8'],[1,'#fff2de'])}${rgAt('roC3',.5,1,1,[0,'#dda06a'],[1,'#f6d3a8'])}${lg('roD',[0,'#e2577a'],[1,'#a3173e'])}</defs>
  <rect width="540" height="960" fill="url(#roA)"/><circle cx="270" cy="260" r="230" fill="url(#roB)"/>`;
  const cx=270,cy=262,R=150,G=[['#5f9a63','#3b7147','#b9d9ae'],['#4a8453','#2c5d3c','#a5cc9c'],['#86b57a','#5c8f5b','#dcefcb']];
  s+=`<g transform="translate(4 8)">${ringShade(cx,cy,R,'#a34a5a',.07)}</g><path d="M270 112A150 150 0 1 1 269 112" fill="none" stroke="#6a7a45" stroke-width="5"/>`;
  // листа: назъбени, на перца
  const rl=(l,w,c)=>{let d=`M0 0`,e='';for(let k=1;k<=6;k++){const t=k/6,q=w*Math.sin(Math.PI*Math.pow(t,.8))*1;d+=`L${P(l*t-1)} ${P(-q-1.4)}L${P(l*t-.4)} ${P(-q+.6)}`;}for(let k=6;k>=1;k--){const t=k/6,q=w*Math.sin(Math.PI*Math.pow(t,.8));e+=`L${P(l*t-.4)} ${P(q-.6)}L${P(l*t-1)} ${P(q+1.4)}`;}return `<path d="${d}L${l} 0${e}Z" fill="${c[0]}"/><path d="M0 0L${l} 0${e}Z" fill="${c[1]}"/><path d="M0 0H${P(l*.85)}M${P(l*.3)} 0l6-6M${P(l*.55)} 0l6-5M${P(l*.3)} 0l6 6M${P(l*.55)} 0l6 5" stroke="${c[2]}" stroke-width=".9" fill="none"/>`;};
  for(let i=0;i<30;i++){const a=i*12+4,[x,y]=pol(cx,cy,R,a),o=i%2;s+=at(x,y,a+90+(o?38:-34),1,rl(40+i%3*5,11,G[i%3]));if(i%3===0)s+=at(x,y,a+90+(o?-20:62),.85,rl(40,11,G[(i+1)%3]));}
  const K={R:()=>rose('url(#roR1)','url(#roR2)','url(#roR3)','#5a0820','#8e1236'),P:()=>rose('url(#roP1)','url(#roP2)','url(#roP3)','#a83a5c','#cf5a80'),C:()=>rose('url(#roC1)','url(#roC2)','url(#roC3)','#b98450','#e8b683')};
  const bd=(a,k,t)=>{const [x,y]=pol(cx,cy,R+20,a);return at(x,y,a+90+t,k,bud(...(a%2?['#e2577a','#b81f49','#3b7147']:['#fbd0d6','#ee8fa6','#4a8453'])));};
  s+=bd(-148,1.05,-52)+bd(-163,.95,50)+bd(33,1.05,-50)+bd(18,.95,52)+bd(-92,.9,-60)+bd(-14,.95,50)+bd(-186,.85,-56);
  [[-122,'P',.8,2],[-103,'C',.62,-3],[-52,'R',1.18,0],[-29,'C',.92,5],[-76,'P',1,3],[-66,'C',.5,-26],[0,'P',.72,0],[52,'P',.95,2],[72,'C',.78,8],[118,'R',1.3,2],[92,'R',.98,-1],[146,'C',1.08,1],[168,'P',.9,2],[132,'P',.66,-30],[104,'C',.56,30],[190,'R',.62,3],[-138,'R',.5,8],[40,'R',.55,-8]].forEach(([a,c,k,d],i)=>{const [x,y]=pol(cx,cy,R+d,a);s+=`<circle cx="${P(x+2)}" cy="${P(y+4)}" r="${P(29*k)}" fill="#5a1a2c" opacity=".16"/>`+at(x,y,i*47,k,K[c]());});
  s+=initialSlot({x:270,y:296,size:152,fill:'url(#roC)'})+dateSlot({x:270,y:335,size:10.5,spacing:3.4,fill:'#8a2440'});
  [[64,150,30],[482,196,-20],[70,392,-40],[474,404,60],[500,318,10],[40,290,70]].forEach(([x,y,a],i)=>s+=`<path d="M-7 0C-6-8 6-8 8-1C6 6-5 7-7 0Z" fill="${i%2?'#f4a3b5':'#d9476a'}" opacity=".8" transform="translate(${x} ${y}) rotate(${a})"/>`);
  return slim(s)+grainRect(21,.1)+ribbon(N_rosette,{a:'#b81f44',b:'#3b7147'});
}
card({
  id: 'w_roses', art: artRoses, top: 488,
  colors: { ink: '#54262f', title: '#8a1536', accent: '#b0284c', muted: '#754650', line: 'rgba(138,21,54,.24)', head: '#8a1536', seal: '#a3173e', panel: 'rgba(255,255,255,.5)', leaf: '#ffe3dc' },
  demo: { h: 'Честит<br>имен ден!', to: 'За Роза и Русалин', w: 'Нека името ви носи красота и уважение, а днешният ден — много обич и цветя!', l: 'Според народния обичай на имен ден се ходи без покана: вратата е отворена, трапезата — сложена, а гостът носи цвете.' },
});
})();
