(()=>{
const at=(x,y,r,k,inner)=>`<g transform="translate(${P(x)} ${P(y)})${r?` rotate(${P(r)})`:''}${k&&k!==1?` scale(${P(k)})`:''}">${inner}</g>`;
const pol=(cx,cy,R,a)=>[cx+R*Math.cos(a*D),cy+R*Math.sin(a*D)];
const rg=(id,...st)=>`<radialGradient id="${id}">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</radialGradient>`;
const lg=(id,...st)=>`<linearGradient id="${id}" x2="0" y2="1">${st.map(([o,c,a])=>`<stop offset="${o}" stop-color="${c}"${a==null?'':` stop-opacity="${a}"`}/>`).join('')}</linearGradient>`;
const dots=(pts,w,c,o)=>`<path d="${pts.map(([x,y])=>`M${P(x)} ${P(y)}h.1`).join('')}" stroke="${c}" stroke-width="${w}" stroke-linecap="round" fill="none"${o?` opacity="${o}"`:''}/>`;
// по-лек запис: един знак след запетаята и общ заоблен край на линиите
const slim=s=>{const n=(t,q)=>t.replace(/-?\d*\.\d+/g,v=>String(Math.round(v*q)/q).replace(/^(-?)0\./,'$1.'));return '<g stroke-linecap="round">'+s.replace(/ stroke-linecap="round"/g,'').replace(/ d="([^"]*)"/g,(m,d)=>` d="${n(d,10).replace(/ +(?=[-A-Za-z])/g,'').replace(/([A-Za-z]) +/g,'$1')}"`).replace(/translate\([^)]*\)/g,m=>n(m,10))+'</g>';};
// лентите горе и долу: всеки ред клетки е къса дебела черта — много по-кратък път от квадратчета
const ribbon=(m,c1,c2,cell=3)=>[[10,c1],[950-m.length*cell,c2||c1]].map(([y,c])=>{const o={};m.forEach((row,j)=>{const w=row.length;for(let i=0,N=540/cell;i<N;){const ch=row[i%w];let k=i;while(k<N&&row[k%w]===ch)k++;if(ch!=='.')(o[ch]=o[ch]||[]).push(`M${i*cell} ${y+(j+.5)*cell}h${(k-i)*cell}`);i=k;}});return Object.entries(o).map(([k,v])=>`<path d="${v.join('')}" stroke="${c[k]}" stroke-width="${cell}" fill="none"/>`).join('');}).join('');
const LEAFR="M50 4 Q56 13 60 19 Q63 23 64 27 Q73 20 84 21 Q80 31 74 39 Q84 43 92 52 Q80 57 68 57 Q59 59 55 66 Q53 70 53 73 Q51 75 50 75Z";
// яворов лист; начало — в основата на дръжката, сочи нагоре, височина ≈71
const maple=(a,b,v)=>`<g transform="translate(-50 -75)"><path d="M50 72C50 82 46 90 38 96" stroke="${b}" stroke-width="3" fill="none" stroke-linecap="round"/><path d="${LEAF}" fill="${a}"/><path d="${LEAFR}" fill="${b}" opacity=".55"/><path d="M50 75V13M50 61L78 26M50 61L82 52M50 61L22 26M50 61L18 52M50 44L58 35M50 44L42 35M50 30L55 23M50 30L45 23M61 47L71 45M39 47L29 45M61 47V37M39 47V37" stroke="${v}" stroke-width="1.3" stroke-opacity=".75" fill="none" stroke-linecap="round"/></g>`;
const N_vine=["..aa........",".abba...c...","..aa..cc....","a....a....aa",".aaaa.aaaa..","....cc..aa..","...c...abba.","........aa.."];
// Първи ден на есента: плодовете на градината
function artAutumn(){
  let s=`<defs>${grain(13)}${lg('auA',[0,'#fbe3b4'],[.5,'#f6cf8e'],[1,'#fbe9c8'])}${rg('auB',[0,'#fffbe6',.95],[1,'#fffbe6',0])}${rg('auC',[0,'#ffa23c'],[.65,'#e8741c'],[1,'#b84c10'])}${rg('auD',[0,'#ffb552'],[.7,'#ee8424'],[1,'#c65a14'])}${rg('auE',[0,'#7f6bb8'],[.55,'#3d2c6b'],[1,'#1d1338'])}${rg('auF',[0,'#ffe884'],[.6,'#eec02f'],[1,'#b98a14'])}${rg('auG',[0,'#ff7a5a'],[.55,'#c92a24'],[1,'#7f1218'])}${rg('auH',[0,'#c98f57'],[.7,'#93602f'],[1,'#5f3a1a'])}${lg('auI',[0,'#a2683a'],[1,'#7c4a24'])}${lg('auJ',[0,'#8fa84a'],[1,'#5a7226'])}</defs>
  <rect width="540" height="960" fill="url(#auA)"/><circle cx="270" cy="230" r="260" fill="url(#auB)"/>`;
  // лоза отгоре
  s+=`<path d="M-10 92C80 116 150 84 236 100C320 116 420 84 550 104" stroke="#6b4527" stroke-width="8" fill="none"/><path d="M-10 90C80 114 150 82 236 98C320 114 420 82 550 102" stroke="#a5754a" stroke-width="2.2" fill="none"/><path d="M150 96C160 130 190 118 184 136C178 150 162 138 170 128M372 100C356 132 340 128 346 146C354 158 366 146 356 138" stroke="#8a6a34" stroke-width="2.2" fill="none" stroke-linecap="round"/>`;
  const vine=(x,y,r,k,a,b,v)=>{const L=[[0,58],[58,52],[-58,52],[118,40],[-118,40]],f=t=>{t=((t+180)%360+360)%360-180;let q=t>172||t<-172?6:20;L.forEach(([c,l])=>{const d=Math.abs(t-c);if(d<44)q=Math.max(q,l*(1-Math.pow(d/44,1.5)*.52));});return q*(1+.075*Math.cos(t*D*24));};
    const pts=(a0,a1)=>{let d='';for(let t=a0;t<=a1;t+=5){const [u,w]=pol(0,0,f(t),t+90);d+='L'+P(u)+' '+P(w);}return d;};
    return at(x,y,r,k,`<path d="M0-4${pts(-175,175)}Z" fill="${a}" stroke="${a}" stroke-width="2" stroke-linejoin="round"/><path d="M0-4${pts(-175,0)}Z" fill="${b}" opacity=".6"/><path d="M0-4V48M0-2L38 22M0-2L-38 22M0-3L29-16M0-3L-29-16M0 18L12 30M0 18L-12 30M17 9L32 8M-17 9L-32 8" stroke="${v}" stroke-width="1.7" fill="none" stroke-linecap="round"/>`);};
  s+=vine(58,104,14,1.05,'#d9862c','#b85a1c','#ffd890')+vine(486,102,-12,1.05,'#c94f24','#93301a','#ffc08a')+vine(410,96,10,.72,'#e0a83a','#bd7f22','#fff0b0')+vine(132,94,-8,.7,'#a9a63c','#7c7f28','#eef0b0');
  // гроздовете
  const grape=(x,y,k,rows)=>{let o='';rows.forEach(([n,yy],j)=>{for(let i=0;i<n;i++)o+=`<circle cx="${P((i-(n-1)/2)*19+(j%2?2:-1))}" cy="${yy+((i*7)%3)}" r="11.5" fill="url(#auE)"/>`;});const hl=[];rows.forEach(([n,yy],j)=>{for(let i=0;i<n;i++)hl.push([(i-(n-1)/2)*19+(j%2?2:-1)-3.5,yy+((i*7)%3)-4]);});return at(x,y,0,k,`<path d="M0-30V6" stroke="#6b4527" stroke-width="4" stroke-linecap="round"/>`+o+dots(hl,3.6,'#d9d0f5',.75));};
  s+=grape(218,142,1,[[4,0],[5,16],[4,32],[4,48],[3,64],[2,80],[1,95]])+grape(322,136,.86,[[3,0],[4,16],[4,32],[3,48],[2,64],[1,79]]);
  s+=vine(262,100,4,.95,'#e07a24','#b84a18','#ffd58a');
  // масата
  s+=`<ellipse cx="270" cy="448" rx="236" ry="22" fill="#a5652c" opacity=".28"/><ellipse cx="270" cy="446" rx="206" ry="15" fill="#7c4a24" opacity=".3"/>`;
  // тиквата
  let p='';[[-92,40,'C'],[92,40,'C'],[-62,48,'D'],[62,48,'D'],[-30,46,'C'],[30,46,'C'],[0,40,'D']].forEach(([x,w,g])=>p+=`<ellipse cx="${x}" cy="0" rx="${w}" ry="${P(76-Math.abs(x)*.14)}" fill="url(#au${g})" stroke="#a84a10" stroke-width="1.4" stroke-opacity=".6"/>`);
  s+=at(270,372,0,1,p+`<path d="M-14-70C-12-88-22-98-34-104L-16-112C-2-104 8-90 14-70C6-62-8-62-14-70Z" fill="url(#auJ)"/><path d="M-4-72C-6-88-14-98-24-106M6-70C2-86-4-96-14-106" stroke="#46591c" stroke-width="1.6" fill="none"/><path d="M-60-44C-68-22-68 4-62 26M-26-52C-30-28-30 0-26 26" stroke="#ffd9a0" stroke-width="5" stroke-opacity=".55" fill="none" stroke-linecap="round"/>`);
  // дюля, ябълка, орехи
  s+=at(424,400,8,1,`<path d="M-6-52C-26-54-32-36-40-20C-52 6-44 40-6 44C36 46 50 14 42-12C36-30 24-34 14-46C8-52 0-52-6-52Z" fill="url(#auF)" stroke="#a87c12" stroke-width="1"/><path d="M-2-52C-2-62 2-68 8-72" stroke="#6b4527" stroke-width="4" stroke-linecap="round" fill="none"/><path d="M4-60C14-78 34-78 44-68C34-56 18-52 4-60Z" fill="#8a9a3c"/><path d="M4-60C18-66 32-68 44-68" stroke="#e3ecab" stroke-width="1.2" fill="none"/><path d="M-26-22C-34-4-34 10-28 22" stroke="#fff8cf" stroke-width="6" stroke-opacity=".75" stroke-linecap="round" fill="none"/>`);
  s+=at(112,404,-6,1,`<path d="M0-32C-16-46-46-36-44-4C-42 26-18 44 0 36C18 44 42 26 44-4C46-36 16-46 0-32Z" fill="url(#auG)"/><path d="M0-30C-2-42 2-50 8-56" stroke="#5f3a1a" stroke-width="3.6" stroke-linecap="round" fill="none"/><path d="M-14-33C-6-28 6-28 14-33" stroke="#6b0f14" stroke-width="2" stroke-opacity=".6" fill="none" stroke-linecap="round"/><path d="M-30-14C-32 0-28 12-22 20" stroke="#ffd9c4" stroke-width="5" stroke-opacity=".75" stroke-linecap="round" fill="none"/>`);
  const nut=(x,y,r,k)=>at(x,y,r,k,`<path d="M0-22C16-22 22-10 21 2C19 16 8 22 0 24C-8 22-19 16-21 2C-22-10-16-22 0-22Z" fill="url(#auH)"/><path d="M0-22C4-8-4 6 0 24M-12-14C-6-6-14 2-9 14M12-14C6-6 14 2 9 14M-18-2C-14 2-18 8-14 12M18-2C14 2 18 8 14 12" stroke="#5a3515" stroke-width="1.5" fill="none" stroke-linecap="round"/>`);
  s+=nut(176,436,16,.95)+nut(206,446,-34,.8)+nut(352,442,-14,.95);
  s+=at(34,300,-28,.5,maple('#d9642a','#a83f1a','#ffd08a'))+at(496,300,32,.56,maple('#e0a02c','#b8741a','#fff0b0'))+at(62,232,150,.36,maple('#b83a24','#8a2418','#ffb890'))+at(462,232,-130,.34,maple('#d97a24','#a84c18','#ffd890'));
  return slim(s)+grainRect(13,.14)+ribbon(N_vine,{a:'#8f2f1c',b:'#e08a2a',c:'#6a7a26'});
}
card({
  id: 'autumn', art: artAutumn, top: 492,
  colors: { ink: '#4d2c18', title: '#7a2a16', accent: '#9a4412', muted: '#6b4a30', line: 'rgba(122,42,22,.26)', head: '#7a3a18', seal: '#8f2f1c', panel: 'rgba(255,255,255,.42)', leaf: '#ffd890' },
  demo: { h: 'Честит първи ден<br>на есента!', w: 'Нека есента напълни дома ви с плодове, цветове и спокойни дни край близките ви хора!', l: 'На есенното равноденствие денят и нощта са почти равни. По градините и лозята е време за бране, а в избата — за зимнина.' },
});
})();
