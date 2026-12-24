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
// лист с тъмна половина и жилка; сочи надясно
const leaf2=(l,w,a,b,v)=>`<path d="${leaf(l,w)}" fill="${a}"/><path d="M0 0C${P(l*.3)} ${w} ${P(l*.7)} ${w} ${l} 0Z" fill="${b}"/>${v?`<path d="M0 0H${P(l*.86)}" stroke="${v}" stroke-width=".9" fill="none"/>`:''}`;
const olive=(g,x,y,r,k=1)=>`<g transform="translate(${P(x)} ${P(y)}) rotate(${r})"><ellipse rx="${P(7.6*k)}" ry="${P(10.4*k)}" fill="${g}"/><ellipse cx="${P(-2.6*k)}" cy="${P(-3.6*k)}" rx="${P(1.6*k)}" ry="${P(2.8*k)}" fill="#fff" opacity=".5"/></g>`;
const N_fern=["a..a..b..a..a..","aa.aa.b.aa.aa.c",".aa.aabaa.aa.cc","..aa.aba.aa...c",".aa.aabaa.aa...","aa.aa.b.aa.aa..","a..a..b..a..a.."];
// Маслинови клонки над разтворена книга — за учители, книжовници и свети отци
function artOlive(){
  let s=`<defs>${grain(29)}${rgAt('olA',.5,.28,.9,[0,'#fdfbee'],[.5,'#eceedb'],[1,'#c9d0b4'])}${rg('olB',[0,'#fff',.95],[1,'#fff',0])}${lg('olC',[0,'#6b7a35'],[1,'#38471c'])}${rg('olD',[0,'#8f9a4a'],[1,'#3f4a1e'])}${rg('olE',[0,'#7a5a78'],[1,'#2f1c34'])}${lg('olF',[0,'#fffdf4'],[1,'#e6dcc0'])}${lg('olG',[0,'#9a4a2c'],[1,'#5f2716'])}${lg('olH',[0,'#e6c069'],[1,'#a87820'])}</defs>
  <rect width="540" height="960" fill="url(#olA)"/><circle cx="270" cy="240" r="235" fill="url(#olB)"/>`;
  const cx=270,cy=246,R=146;
  // клонка: от книгата нагоре, леко отваряща се на върха
  const pt=(m,t)=>{const a=78-t*150;return pol(cx,cy,R+t*6,m>0?a:180-a);};
  const side=m=>{let d='',o='';for(let k=0;k<=24;k++){const [x,y]=pt(m,k/24);d+=(k?'L':'M')+P(x)+' '+P(y);}
    o+=`<path d="${d}" stroke="#a9ad8c" stroke-opacity=".35" stroke-width="16" fill="none" stroke-linecap="round" transform="translate(4 8)"/><path d="${d}" stroke="#6b5636" stroke-width="5" fill="none" stroke-linecap="round" stroke-linejoin="round"/><path d="${d}" stroke="#a58a5c" stroke-width="1.6" fill="none"/>`;
    const C=[['#8fa36a','#5f7a45','#dfe8c4'],['#a9b98a','#7f9466','#f0f4dc'],['#6f8a4e','#48642f','#c9d9a8'],['#c3cda8','#94a57c','#fafbe8']];
    for(let k=1;k<=17;k++){const t=k/17.5,[x,y]=pt(m,t),[u,v]=pt(m,Math.min(1,t+.01)),[p,q]=pt(m,t-.01),dir=Math.atan2(v-q,u-p)/D;
      o+=at(x,y,dir+34+(k%3)*5,1,leaf2(50-t*14,6.4,...C[k%4]))+at(x,y,dir-36-(k%3)*4,1,leaf2(48-t*12,6.4,...C[(k+2)%4]));}
    {const [x,y]=pt(m,1),[p,q]=pt(m,.98);o+=at(x,y,Math.atan2(y-q,x-p)/D,1,leaf2(36,6,...C[1]));}
    [.12,.24,.37,.5,.62,.74,.86].forEach((t,i)=>{const s2=i%2?1:-1,[x,y]=pt(m,t),a=(m>0?78-t*150:180-(78-t*150)),[u,v]=pol(x,y,17*s2,a);o+=`<path d="M${P(x)} ${P(y)}L${P(u)} ${P(v)}" stroke="#7f8a4e" stroke-width="1.8"/>`+olive(i%3===1?'url(#olE)':'url(#olD)',u,v,a+90+(i*23)%40,1.08-t*.15);if(i%2===0){const [e,f]=pol(x,y,-15*s2,a+16);o+=olive(i%3===2?'url(#olE)':'url(#olD)',e,f,a+70,.92);}});
    return o;};
  s+=side(1)+side(-1);
  // книгата
  s+=at(270,424,0,1,`<ellipse cy="40" rx="126" ry="9" fill="#5a5f38" opacity=".28"/><path d="M-112-18C-74-30-30-26 0-10C30-26 74-30 112-18V34C74 24 30 28 0 42C-30 28-74 24-112 34Z" fill="url(#olG)"/>
   <path d="M-104-26C-70-38-28-34 0-16V34C-28 20-70 16-104 26Z" fill="#d9cda8"/><path d="M104-26C70-38 28-34 0-16V34C28 20 70 16 104 26Z" fill="#cfc29a"/>
   <path d="M-104-30C-70-42-28-38 0-20V30C-28 16-70 12-104 22Z" fill="url(#olF)"/><path d="M104-30C70-42 28-38 0-20V30C28 16 70 12 104 22Z" fill="url(#olF)"/><path d="M0-20V30C-10 24-20 21-30 19V-32C-18-30-8-26 0-20Z" fill="#b5a87c" opacity=".35"/><path d="M0-20V30C6 26 12 24 18 22V-29C12-27 6-24 0-20Z" fill="#b5a87c" opacity=".25"/>
   <path d="M-76-26C-62-29-48-29-34-26M-90-14C-70-19-48-19-26-13M-90-4C-70-9-48-9-26-3M-90 6C-70 1-48 1-26 7M34-26C48-29 62-29 90-24M26-13C48-19 70-19 90-14M26-3C48-9 70-9 90-4M26 7C48 1 70 1 90 6" stroke="#8a7c54" stroke-width="1.8" stroke-opacity=".75" fill="none" stroke-linecap="round"/><path d="M-94-30H-82V-19C-86-18-90-17-94-16Z" fill="#b5381f"/>
   <path d="M-6-22C-4-8-6 20-10 52L-3 46L4 54C6 20 4-4 4-21Z" fill="#b5381f"/><path d="M4-21C4-4 6 20 4 54L0 49C2 20 1-4 0-20Z" fill="#7f2212" opacity=".6"/>`);
  s+=initialSlot({x:270,y:278,size:152,fill:'url(#olC)'})+dateSlot({x:270,y:317,size:10.5,spacing:3.4,fill:'#6b3a1a'});
  s+=sparkle(270,92,9,'#c99a3e',.9)+sparkle(70,122,7,'#c99a3e',.6)+sparkle(474,120,7,'#c99a3e',.6)+sparkle(52,400,6,'#c99a3e',.55)+sparkle(490,392,6,'#c99a3e',.55);
  return slim(s)+grainRect(29,.12)+ribbon(N_fern,{a:'#5f7a35',b:'#b5381f',c:'#a87820'});
}
card({
  id: 'w_olive', art: artOlive, top: 498,
  colors: { ink: '#363d22', title: '#3f4f1c', accent: '#9a3a1c', muted: '#535a3a', line: 'rgba(63,79,28,.3)', head: '#4a5a24', seal: '#4a5a24', panel: 'rgba(255,255,255,.5)', leaf: '#f3ecc4' },
  demo: { h: 'Честит имен ден!', to: 'За Климент и Климентина', w: 'Нека мъдростта и мирът вървят с вас, а добрата книга винаги е наблизо!', l: 'Св. Климент Охридски е ученик на светите братя Кирил и Методий — учител и книжовник, основал школа, в която учили хиляди.' },
});
})();
