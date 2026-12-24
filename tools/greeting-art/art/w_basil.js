(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const rgAt=(id,cx,cy,r,...st)=>rg(id,...st).replace('<radialGradient',`<radialGradient cx="${cx}" cy="${cy}" r="${r}"`);
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const ringShade=(cx,cy,R,c,o)=>[34,24,14].map(w=>`<circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="${c}" stroke-width="${w}" opacity="${o}"/>`).join('');
// лист от здравец (длановиден, назъбен); дръжката излиза надолу
function geraniumLeaf(R,a,b,v){
  const tips=[0,46,-46,92,-92,138,-138],pt=(r,t)=>pol(0,0,r,t-90);let o=[];
  const L=[-138,-92,-46,0,46,92,138],len=t=>R*(1-Math.abs(t)/138*.22);
  let d='';L.forEach((t,i)=>{const q=len(t),p=[[.42,-22],[.82,-15],[.8,-7],[1,0],[.8,7],[.82,15],[.42,22]];p.forEach(([k,u],j)=>{const [x,y]=pt(q*k,t+u);d+=(d?'L':'M')+P(x)+' '+P(y);});});d+=`L0 ${P(R*.1)}Z`;
  let r='';[0,46,92,138].forEach((t,i)=>{const q=len(t),p=i?[[.42,-22],[.82,-15],[.8,-7],[1,0],[.8,7],[.82,15],[.42,22]]:[[1,0],[.8,7],[.82,15],[.42,22]];p.forEach(([k,u])=>{const [x,y]=pt(q*k,t+u);r+=(r?'L':'M')+P(x)+' '+P(y);});});r+=`L0 ${P(R*.1)}Z`;
  let ve='';L.forEach(t=>{const [x,y]=pt(len(t)*.86,t);ve+=`M0 0L${P(x)} ${P(y)}`;});
  return `<path d="M0 0V${P(R*1.2)}" stroke="${b}" stroke-width="2.4" stroke-linecap="round"/><path d="${d}" fill="${a}" stroke="${a}" stroke-width="2" stroke-linejoin="round"/><path d="${r}" fill="${b}" opacity=".5"/><path d="${ve}" stroke="${v}" stroke-width="1" stroke-opacity=".75" fill="none"/>`;
}
// цвят на здравец, r≈15
function geranium(a,b,ln){
  let s='';for(let k=0;k<5;k++)s+=`<path d="M0 0C-9-5-9-15-2.5-15.5C-1-15.5 1-15.5 2.5-15.5C9-15 9-5 0 0Z" fill="${k%2?a:b}" transform="rotate(${k*72})"/>`;
  s=`<g stroke="${ln}" stroke-width=".6">${s}</g>`;let v='';for(let k=0;k<5;k++){for(const u of [-8,8]){const [x,y]=pol(0,0,4,k*72-90),[p,q]=pol(0,0,11,k*72-90+u);v+=`M${P(x)} ${P(y)}L${P(p)} ${P(q)}`;}}
  const t=[];for(let k=0;k<6;k++)t.push(pol(0,0,5.5,k*60+20));
  return s+`<path d="${v}" stroke="${ln}" stroke-width=".7" fill="none"/>`+dots(t,2,'#fff0c4')+`<circle r="2" fill="${ln}"/>`;
}
const N_cross=["a...a...b...",".a.a...bbb..","..a...bbcbb.",".a.a...bbb..","a...a...b..."];
// Венец от босилек и здравец, вързан с червена прежда, върху бяло ленено платно
function artBasil(){
  let s=`<defs>${grain(22)}${rgAt('baA',.5,.28,.9,[0,'#ffffff'],[.6,'#faf8f1'],[1,'#ece8da'])}${lg('baB',[0,'#d62a38'],[1,'#8f1220'])}${lg('baC',[0,'#e8404a'],[1,'#a8182a'])}</defs><rect width="540" height="960" fill="url(#baA)"/>`;
  // ленена тъкан
  let w1='',w2='';for(let y=2;y<960;y+=6)w1+=`M0 ${y}H540`;for(let x=2;x<540;x+=6)w2+=`M${x} 0V960`;
  s+=`<path d="${w1}" stroke="#8a7f60" stroke-width=".9" stroke-opacity=".09"/><path d="${w2}" stroke="#8a7f60" stroke-width=".9" stroke-opacity=".07"/>`;
  const cx=270,cy=264,R=150;
  s+=`<g transform="translate(4 7)">${ringShade(cx,cy,R,'#3f5a3a',.06)}</g><circle cx="${cx}" cy="${cy}" r="${R}" fill="none" stroke="#4f7a3a" stroke-width="7"/>`;
  // босилек: стръкчета със срещуположни лъскави листа
  const bl=(l,w,a,b)=>`<path d="M0 0C${P(l*.18)} ${P(-w*1.25)} ${P(l*.68)} ${P(-w*1.2)} ${l} 0C${P(l*.68)} ${P(w*1.2)} ${P(l*.18)} ${P(w*1.25)} 0 0Z" fill="${a}"/><path d="M0 0C${P(l*.18)} ${P(w*1.25)} ${P(l*.68)} ${P(w*1.2)} ${l} 0Z" fill="${b}"/><path d="M0 0H${P(l*.88)}M${P(l*.25+8)} ${P(-w*.6)}L${P(l*.25)} 0l8 ${P(w*.6)}M${P(l*.5+8)} ${P(-w*.5)}L${P(l*.5)} 0l8 ${P(w*.5)}" stroke="#cdeab0" stroke-width=".9" fill="none"/>`;
  const G=[['#4fa63e','#2f7d30'],['#6cbb4c','#459239'],['#3a8f3a','#226b2c']];
  const sprig=k=>at(0,0,0,k,at(0,0,-62,1,bl(33,10.5,...G[2]))+at(0,0,62,1,bl(33,10.5,...G[2]))+`<path d="M0 0H30" stroke="#4f8a3a" stroke-width="2.6"/>`+at(18,0,-44,1,bl(29,9.5,...G[0]))+at(18,0,44,1,bl(29,9.5,...G[0]))+at(28,0,0,1,bl(22,7.5,...G[1])));
  // цъфнало връхче на босилек
  const fl=()=>{const A=[],B=[];let g='';for(let k=0;k<5;k++){const y=-12-k*10,q=7.5-k*.9;A.push([-q,y-1],[q,y-1],[0,y+1.5]);g+=`M0 ${y+3}Q${-q-2} ${y+4} ${P(-q-5)} ${y-5}M0 ${y+3}Q${q+2} ${y+4} ${P(q+5)} ${y-5}`;if(k<4)B.push([0,y-5]);}return `<path d="M0 6V-60${g}" stroke="#3f7a34" stroke-width="2.6" stroke-linecap="round" fill="none"/>`+dots(B,4.6,'#7fb35a')+dots(A,7.4,'#6f8f5c')+dots(A,5.6,'#fff')+dots([[0,-61]],5,'#7fb35a');};
  for(let i=0;i<8;i++){const a=i*45-68;s+=at(...pol(cx,cy,R+14,a+12),a+168,.95,fl())+at(...pol(cx,cy,R-6,a+2),a+196,.85,fl());}
  for(let i=0;i<14;i++){const a=i*360/14-90;s+=at(...pol(cx,cy,R,a),a-90+(i%2?16:-16),i%2?1:1.08,sprig(1));}
  // здравец
  const Z=[['#5a9e58','#357a44','#cfe8bd'],['#7ab866','#4d9350','#e4f4cf']];
  for(let i=0;i<8;i++){const a=i*45-68,c=Z[i%2];s+=at(...pol(cx,cy,R+17,a),a+90,.88,geraniumLeaf(25,...c))+(i%2?at(...pol(cx,cy,R-15,a+9),a-60,.74,geraniumLeaf(25,...Z[1])):'');}
  for(let i=0;i<8;i++){const a=i*45-68;s+=at(...pol(cx,cy,R+4,a+1),i*31,1.18,geranium('#d8283c','#c01c32','#6f0c1c'))+at(...pol(cx,cy,R-12,a-9),i*47,.86,geranium('#e8505c','#d63446','#7f0f20'))+at(...pol(cx,cy,R+20,a-7),i*19,.74,geranium('#d8283c','#c01c32','#6f0c1c'));}
  // червена прежда
  let y1='';for(let i=0;i<8;i++){const a=i*45-46;for(const d of [0,2.2,4.4]){const [x,y]=pol(cx,cy,R-12,a+d),[u,v]=pol(cx,cy,R+12,a+d+3);y1+=`M${P(x)} ${P(y)}L${P(u)} ${P(v)}`;}}
  s+=`<path d="${y1}" stroke="#8f1220" stroke-width="3.4" stroke-linecap="round"/><path d="${y1}" stroke="#e23a46" stroke-width="2.2" stroke-linecap="round"/>`;
  // вързана прежда с пискюли
  const tas=(x,a,c,d)=>at(270+x,cy+R+48,a,1,`<path d="M-7 4L-9 32L-5 28L-3 33L0 28L3 33L5 28L9 32L7 4Z" fill="${c}"/><path d="M-3 8L-4 27M0 8V27M3 8L4 27" stroke="${d}" stroke-width=".9"/><circle r="7.5" fill="${c}"/><path d="M-7 5H7" stroke="${d}" stroke-width="2.4"/>`);
  s+=`<path d="M266 ${cy+R+6}C258 ${cy+R+20} 250 ${cy+R+30} 244 ${cy+R+44}M274 ${cy+R+6}C282 ${cy+R+20} 290 ${cy+R+28} 297 ${cy+R+42}" stroke="#c4202f" stroke-width="3.6" fill="none"/>`+tas(-27,8,'#d62a38','#8f1220')+tas(28,-8,'#e9e0c8','#a5976f')+at(270,cy+R+4,0,.8,`<path d="M0 0C-20-26-54-22-54-2C-54 18-22 18 0 0C20-26 54-22 54-2C54 18 22 18 0 0Z" fill="none" stroke="#8f1220" stroke-width="9"/><path d="M0 0C-20-26-54-22-54-2C-54 18-22 18 0 0C20-26 54-22 54-2C54 18 22 18 0 0Z" fill="none" stroke="#dc3440" stroke-width="6"/><circle r="9" fill="url(#baC)" stroke="#8f1220" stroke-width="1.4"/>`);
  s+=initialSlot({x:270,y:298,size:152,fill:'url(#baB)'})+dateSlot({x:270,y:337,size:10.5,spacing:3.4,fill:'#2c6234'});
  return slim(s)+grainRect(22,.1)+ribbon(N_cross,{a:'#c4202f',b:'#2f7d30',c:'#c4202f'});
}
card({
  id: 'w_basil', art: artBasil, top: 500,
  colors: { ink: '#2f3f2c', title: '#a3162a', accent: '#b81f30', muted: '#4c5c46', line: 'rgba(47,125,48,.32)', head: '#2c6234', seal: '#a3162a', panel: 'rgba(255,255,255,.7)', leaf: '#fff' },
  demo: { h: 'Честит имен ден!', to: 'За Здравка и Васил', w: 'Нека здравецът пази здравето ви, а босилекът — мира и добрата дума в дома!', l: 'Китка от здравец и босилек, вързана с червен конец, е най-българският подарък за добре дошъл гост и за имен ден.' },
});
})();
