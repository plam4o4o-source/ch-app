function artLabour(){
  let s=`<defs>${grain(27)}<radialGradient id="lr1" cx=".5" cy=".25" r=".85"><stop offset="0" stop-color="#ffe9a3"/><stop offset=".4" stop-color="#fccb52"/><stop offset="1" stop-color="#f2a72c"/></radialGradient>
  <linearGradient id="lr2" x2="1" y2="0"><stop offset="0" stop-color="#eef3f5"/><stop offset=".45" stop-color="#a9b8c0"/><stop offset="1" stop-color="#5a6c78"/></linearGradient>
  <linearGradient id="lr3" x2="1" y2="0"><stop offset="0" stop-color="#d99a56"/><stop offset=".5" stop-color="#b06c30"/><stop offset="1" stop-color="#7a431a"/></linearGradient>
  <linearGradient id="lr4" x2="1" y2="1"><stop offset="0" stop-color="#dcb27a"/><stop offset="1" stop-color="#a87440"/></linearGradient>
  <linearGradient id="lr5" x2="1" y2="0"><stop offset="0" stop-color="#e9c794"/><stop offset=".5" stop-color="#d2a566"/><stop offset="1" stop-color="#b58248"/></linearGradient>
  <linearGradient id="lr6" x2="0" y2="1"><stop offset="0" stop-color="#e23b3f"/><stop offset="1" stop-color="#98131f"/></linearGradient>
  <linearGradient id="lr7" x2="1" y2="0"><stop offset="0" stop-color="#7fae55"/><stop offset="1" stop-color="#33682f"/></linearGradient>
  <linearGradient id="lr8" x2="1" y2="0"><stop offset="0" stop-color="#3f9fd0"/><stop offset=".5" stop-color="#1f74a8"/><stop offset="1" stop-color="#124c74"/></linearGradient>
  <radialGradient id="lr9"><stop offset="0" stop-color="#fffbe0" stop-opacity=".95"/><stop offset="1" stop-color="#fff2b0" stop-opacity="0"/></radialGradient></defs>
  <rect width="540" height="960" fill="url(#lr1)"/>`;
  let ry='';for(let i=0;i<30;i++){const a=(i*12+6)*D,q=440;ry+=`M270 270L${P(270+q*Math.cos(a-.05))} ${P(270+q*Math.sin(a-.05))}L${P(270+q*Math.cos(a+.05))} ${P(270+q*Math.sin(a+.05))}Z`;}
  s=s.replace('</defs>','<radialGradient id="lr10"><stop offset=".2" stop-color="#fff4bd" stop-opacity=".75"/><stop offset=".85" stop-color="#fff4bd" stop-opacity="0"/></radialGradient></defs>');
  s+=`<path d="${ry}" fill="url(#lr10)"/><circle cx="270" cy="250" r="190" fill="url(#lr9)"/>`;
  const T=(a,b)=>`<g transform="translate(270 430) rotate(${a})">${b}</g>`;
  // класове
  const wheat=l=>{let o=`<path d="M0 0Q6 ${-l*.5} 0 ${-l}" stroke="#a8741c" stroke-width="3" fill="none"/>`;for(let i=0;i<8;i++){const y=-l+8+i*10;[-1,1].forEach(m=>o+=`<path d="M0 ${y+7}C${m*3} ${y-1} ${m*9} ${y-6} ${m*12} ${y-12}C${m*13} ${y-3} ${m*9} ${y+6} 0 ${y+7}Z" fill="${m<0?'#e8a92c':'#c98518'}"/><path d="M${m*11} ${y-10}l${m*7} -17" stroke="#b97a18" stroke-width="1.1"/>`);}return o+`<path d="M0 ${-l+10}C-6 ${-l} -4 ${-l-8} 0 ${-l-13}C4 ${-l-8} 6 ${-l} 0 ${-l+10}Z" fill="#f0b63a"/><path d="M0 ${-l-10}v-18" stroke="#b97a18" stroke-width="1.1"/>`;};
  s+=T(-47,wheat(262))+T(47,wheat(262))+T(-39,wheat(292))+T(39,wheat(292));
  // мистрия, лъжица за готвене, чук, ключ, молив, четка
  s+=T(-28,`<rect x="-6" y="-230" width="12" height="220" rx="5" fill="url(#lr3)"/><path d="M-46-262C-46-272-38-276-30-275L22-271V-237L-30-233C-38-232-46-236-46-246Z" fill="url(#lr2)"/><path d="M22-271C36-275 48-280 58-292C56-274 50-250 32-239L22-237Z" fill="#7d8f9a"/><rect x="-11" y="-276" width="22" height="44" rx="3" fill="#6b7d88"/><path d="M-42-268L16-266" stroke="#fff" stroke-width="3" opacity=".7" stroke-linecap="round"/>`);
  s+=T(27,`<path d="M-10 0V-222C-26-230-32-248-28-264C-26-274-20-282-13-286V-258L0-250L13-258V-286C20-282 26-274 28-264C32-248 26-230 10-222V0Z" fill="url(#lr2)"/><path d="M-4-214V-20" stroke="#5a6c78" stroke-width="5" opacity=".5" stroke-linecap="round"/><path d="M-23-262C-23-270-20-274-17-277" stroke="#fff" stroke-width="3" fill="none" opacity=".8" stroke-linecap="round"/>`);
  s+=T(-13,`<path d="M-12 0V-262L0-300L12-262V0Z" fill="#e9b93a"/><path d="M-12 0V-262L-5-266V0Z" fill="#ffd866"/><path d="M12 0V-262L5-266V0Z" fill="#b9821a"/><path d="M-12-262L0-300L12-262Q8-268 4-262Q0-268-4-262Q-8-268-12-262Z" fill="#f6dcb0"/><path d="M-4-288L0-300L4-288Q0-291-4-288Z" fill="#2c3440"/>`);
  s+=T(13,`<path d="M-6 0V-190H6V0Z" fill="url(#lr8)"/><path d="M-6-190C-12-214-16-222-16-232H16C16-222 12-214 6-190Z" fill="url(#lr8)"/><rect x="-18" y="-256" width="36" height="26" rx="2" fill="url(#lr2)"/><path d="M-18-239H18M-18-247H18" stroke="#5a6c78" stroke-width="1.6"/><path d="M-17-256C-20-276-12-288-10-312C-6-300-4-304 0-316C3-304 8-306 11-314C12-292 21-276 17-256Z" fill="#6b4024"/><path d="M-13-284C-11-296-11-300-10-312C-6-300-4-304 0-316C3-304 8-306 11-314C11-300 13-292 15-284C8-278-6-278-13-284Z" fill="#d6343c"/><path d="M-6-260V-282M2-258V-284M9-260V-280" stroke="#3e2210" stroke-width="1.6" opacity=".6"/>`);
  s+=T(0,`<path d="M-5 0V-236H5V0Z" fill="url(#lr5)"/><path d="M0-316C17-316 22-298 20-282C18-264 10-250 5-234H-5C-10-250-18-264-20-282C-22-298-17-316 0-316Z" fill="url(#lr5)"/><path d="M0-307C12-307 15-294 13-282C11-270 6-262 0-258C-6-262-11-270-13-282C-15-294-12-307 0-307Z" fill="#a87440" opacity=".7"/>`);
  // листа
  const lf=(x,y,l,w,a)=>`<g transform="translate(${x} ${y}) rotate(${a})"><path d="${leaf(l,w)}" fill="url(#lr7)"/><path d="M6 0H${l-10}" stroke="#d3e6a8" stroke-width="1.2" opacity=".6"/></g>`;
  [[196,342,74,12,-160],[344,342,74,12,-20],[180,372,66,11,170],[360,372,66,11,10],[230,300,62,10,-125],[312,300,62,10,-55]].forEach(q=>s+=lf(...q));
  // карамфили
  const carn=(x,y,q,sd)=>{const r=rnd(sd*131+7);let o=`<g transform="translate(${x} ${y})"><circle cy="5" r="${P(q*.95)}" fill="#5e0d14" opacity=".28"/>`;
    [[1,9,['#9c121e','#b51b28']],[.8,8,['#c42430','#d5303a']],[.58,7,['#dd3a3f','#ea5353']],[.36,5,['#f0686a','#f88f8a']]].forEach(([k,n,c],j)=>{for(let i=0;i<n;i++){const a=(i*360/n+j*23+sd*31+(r()-.5)*12)*D,h=Math.PI/n*1.32,R=q*k*(.92+r()*.14);let d='M0 0';for(let z=0;z<=8;z++){const b=a-h+2*h*z/8,u=R*(z===0||z===8?.8:z%2?1.04:.91);d+='L'+P(u*Math.cos(b))+' '+P(u*Math.sin(b));}
      o+=`<path d="${d}Z" fill="${c[i%2]}" stroke="#7a0c18" stroke-opacity=".32" stroke-width=".9" stroke-linejoin="round"/>`;}});return o+'</g>';};
  s+=carn(192,316,32,2)+carn(350,316,32,5)+carn(270,300,35,3)+carn(226,350,36,4)+carn(316,350,36,6);
  // опаковъчна хартия и панделка
  s+=`<path d="M150 352C176 372 214 384 246 386L270 398L296 386C326 384 364 372 390 352L346 424L306 440L334 480H206L236 440L196 424Z" fill="url(#lr4)"/><path d="M150 352C176 372 214 384 246 386L236 440L196 424Z" fill="#ecc994"/><path d="M390 352C364 372 326 384 296 386L306 440L346 424Z" fill="#c4935a"/><path d="M246 386L270 398L296 386L300 438H240Z" fill="#d8ad74"/><path d="M236 446L206 480H334L306 446Z" fill="#c4935a"/><path d="M236 446L206 480H250L262 446Z" fill="#e2ba82"/><path d="M168 372L236 436M372 372L306 436M196 392L240 438M344 392L302 438M250 452L232 480M290 452L306 480M270 452V480" stroke="#9a6a34" stroke-width="1.2" opacity=".55"/>`;
  s+=`<path d="M232 432Q270 446 308 432L310 448Q270 462 230 448Z" fill="url(#lr6)"/><path d="M270 442C240 410 196 416 202 438C208 460 248 456 270 442Z" fill="url(#lr6)"/><path d="M270 442C300 410 344 416 338 438C332 460 292 456 270 442Z" fill="url(#lr6)"/><path d="M262 440C242 426 218 424 214 436M278 440C298 426 322 424 326 436" stroke="#6e0a14" stroke-width="2" fill="none" opacity=".5"/><path d="M264 446C252 462 236 472 214 478L230 482L232 494C252 484 268 470 274 450Z" fill="#c8202c"/><path d="M276 446C288 462 304 472 326 478L310 482L308 494C288 484 272 470 266 450Z" fill="#a8161f"/><ellipse cx="270" cy="443" rx="13" ry="12" fill="#e8484a"/><path d="M262 438Q270 433 278 438" stroke="#ffb0a8" stroke-width="2" fill="none" stroke-linecap="round"/>`;
  return s+grainRect(27,.12)+bands(["..r..r..g...","...rr..ggg..","rrrrrr..g...","...rr..ggg..","..r..r..g..."],{r:'#b31c28',g:'#3c7a34'},4);
}
card({
  id: 'labour', art: artLabour, top: 510,
  colors: { ink: '#4a2a12', title: '#8a1420', accent: '#97151f', muted: '#5e3c1a', line: 'rgba(120,50,20,.38)', head: '#7a3a10', seal: '#97151f', panel: 'rgba(255,250,225,.42)', leaf: '#ffe9a3' },
  demo: { h: 'Честит Ден на труда!', w: 'Благодарим на всички, чиито ръце строят, садят, лекуват, учат и творят. Почивайте със здраве!', l: 'На 1 май светът отбелязва Деня на труда и на международната работническа солидарност. У нас е официален празник, а карамфилът е неговото цвете.' },
});
