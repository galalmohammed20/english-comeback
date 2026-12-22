'use strict';
const groupCounts=[20,16,20,32,0,0];
const groupNames=['Step Forward A/B + Ventures 1A','Top Notch Fundamentals A/B/C','Top Notch 1A/B + Speak Now 1','Top Notch 2A/B + Let’s Talk 1 + Live Grammar','Passages 1 + Let’s Talk 2 + Weaving It Together','Passages 2 + Let’s Talk 3'];
const validGroupDates=x=>x&&typeof x==='object'&&!Array.isArray(x)&&Object.entries(x).every(([k,v])=>/^[0-5]$/.test(k)&&typeof v==='string'&&/^\d{4}-\d{2}-\d{2}$/.test(v)&&!isNaN(new Date(v+'T12:00:00')));
function groupPlans(i){return state.plans.filter(p=>p.phase===i)}
function groupSuggested(i){
  if(state.groupDates[i])return state.groupDates[i];
  let plans=groupPlans(i).map(p=>p.date).sort();if(plans.length)return plans[0];
  const today=iso(),last=state.plans.filter(p=>p.phase<i).map(p=>p.date).sort().pop();
  let day=i===0&&today<'2026-12-26'?'2026-12-26':today;
  if(last&&last>=day)day=dateShift(last,1);
  while(new Date(day+'T12:00:00').getDay()===state.rest)day=dateShift(day,1);
  return day;
}
function groupDateCard(i){const list=groupPlans(i),dates=list.map(p=>p.date).sort(),done=list.filter(p=>p.done).length,ready=groupCounts[i]>0;return '<article class="card group-date-card"><div class="between"><h3>'+t(phases[i].n,phases[i].ar)+'</h3><span class="pill">'+(ready?(list.length?t('Scheduled','مجدولة'):t('Ready','جاهزة')):t('Date preference','موعد مقترح'))+'</span></div><p dir="ltr" class="muted">'+e(groupNames[i])+'</p>'+(list.length?'<div class="group-date-range"><span>'+t('Actual dates','التواريخ الفعلية')+'</span><b dir="ltr">'+e(dates[0])+' — '+e(dates.at(-1))+'</b><span>'+done+'/'+list.length+' '+t('completed','مكتملة')+'</span></div>':'')+'<form class="fields group-date-form" data-group-date="'+i+'"><label>'+t(list.length?'Reschedule remaining lessons from':'Choose start date',list.length?'إعادة جدولة المتبقي من تاريخ':'اختر تاريخ البداية')+'<input type="date" name="start" required value="'+e(groupSuggested(i))+'"></label><button class="btn primary">'+(ready?(list.length?t('Update remaining dates','تحديث تواريخ المتبقي'):t('Schedule group','جدولة المجموعة')):t('Save start date','حفظ تاريخ البداية'))+'</button></form>'+(ready?'<small class="muted">'+groupCounts[i]+' '+t('study days; rest day and occupied dates skipped.','يوم دراسة؛ يتم تجاوز يوم الراحة والتواريخ المشغولة.')+'</small>':'<small class="muted">'+t('Saved as a preference until the detailed course plan is ready.','يُحفظ الموعد حتى تصبح خطة المجموعة التفصيلية جاهزة.')+'</small>')+'<div class="group-open">'+btn(t('Open group','فتح المجموعة'),'phase:'+i)+'</div></article>'}
function groupDatePanel(){return '<section class="card group-date-intro"><div><h2>'+t('Start dates by group','تاريخ بداية كل مجموعة')+'</h2><p>'+t('Choose each group independently. Completed sessions and other groups keep their existing dates. Remaining sessions skip rest days and occupied days.','حدد موعد كل مجموعة بصورة مستقلة. تحتفظ الجلسات المكتملة والمجموعات الأخرى بمواعيدها؛ تتجاوز الجلسات المتبقية أيام الراحة والتواريخ المشغولة.')+'</p></div></section><div class="group-date-grid">'+phases.map((_,i)=>groupDateCard(i)).join('')+'</div>'}
function buildGroupSessions(i,start){
  const existing=state.plans;try{state.plans=[];if(i===0){scheduleIntro(start);scheduleVentures(start);scheduleFoundationEnd(start)}else if(i===1)scheduleFund(start);else if(i===2)scheduleElem(start);else if(i===3)scheduleMid(start);return state.plans.slice()}finally{state.plans=existing}
}
function updateGroupDate(i,start){
  if(!Number.isInteger(i)||i<0||i>5||!validGroupDates({[i]:start}))return;
  const old=state.plans.slice(),oldPrefs={...state.groupDates};state.groupDates[i]=start;
  if(!groupCounts[i]){save();render();if(storageOK)toast(t('Start date preference saved','تم حفظ تاريخ البداية المقترح'));else state.groupDates=oldPrefs;return}
  const original=buildGroupSessions(i,start),ids=new Set(original.map(x=>x.id));const oldMap=new Map(old.map(x=>[x.id,x]));
  const preserved=old.filter(p=>!ids.has(p.id)||p.done);const remaining=original.filter(p=>!oldMap.get(p.id)?.done).map(p=>({...p,...oldMap.get(p.id)}));
  if(!remaining.length){state.groupDates=oldPrefs;toast(t('All sessions in this group are completed. Dates were not changed.','كل جلسات هذه المجموعة مكتملة؛ لم تتغير تواريخها.'));return}
  const occupied=new Set(preserved.map(p=>p.date));
  const priorLast=preserved.filter(p=>p.phase<i||p.phase===i&&p.done).map(p=>p.date).sort().pop();
  let d=priorLast&&priorLast>=start?dateShift(priorLast,1):start;
  for(const p of remaining){while(occupied.has(d)||new Date(d+'T12:00:00').getDay()===state.rest)d=dateShift(d,1);p.date=d;occupied.add(d);d=dateShift(d,1)}
  state.plans=[...preserved,...remaining];
  save();if(!storageOK){state.plans=old;state.groupDates=oldPrefs;render();return}
  render();const first=remaining[0].date,last=remaining.at(-1).date;toast(t('Scheduled '+remaining.length+' sessions: '+first+' to '+last,'تمت جدولة '+remaining.length+' جلسة: '+first+' إلى '+last));
}
