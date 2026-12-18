'use strict';
(() => {
const $ = id => document.getElementById(id);
// Encodes untrusted text for HTML output.
const escape = v => String(v ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
let state, doc, reference, baseline='', comparison=null, testedXml=null, busy=false, resultPage=0;
// Performs the label operation.
const label = key => key.replace(/([a-z])([A-Z])/g,'$1 $2').replace(/-/g,' ').replace(/^./,s=>s.toUpperCase());
// Performs the parse operation.
function parse(text) { const d = new DOMParser().parseFromString(text,'application/xml'); if(d.querySelector('parsererror')) throw Error('Invalid XML. Correct the advanced XML before continuing.'); return d; }
// Performs the text operation.
function text() { return $('xml').value; }
// Performs the message operation.
function message(value,error=false) { $('message').textContent=value; $('message').className=error?'error':''; }
// Performs the controls operation.
function controls() {
 for(const id of ['validate','compare','download']) $(id).disabled=busy || !state;
 for(const id of ['scope','case-number','test-plan','vaccine-group']) $(id).disabled=busy;
 $('reload').disabled=busy; $('branch').disabled=busy; $('xml').disabled=busy;
 document.querySelectorAll('#rules input,#rules select,#vaccine-mappings input,.node').forEach(e=>e.disabled=busy);
 $('save').disabled=busy || !state || text()===baseline || testedXml!==text();
 $('results-download').disabled=!comparison;
}
// Performs the changed operation.
function changed() {
 $('dirty').textContent=text()===baseline?'Saved source':'Unsaved draft';
 if(comparison && testedXml!==text()) message('Draft changed. Compare again before saving. Previous results are stale.');
 const old=baseline.split('\n'), now=text().split('\n'); let start=0;
 while(start<old.length && start<now.length && old[start]===now[start]) start++;
 let endOld=old.length,endNew=now.length;
 while(endOld>start && endNew>start && old[endOld-1]===now[endNew-1]) {endOld--;endNew--;}
 $('diff').textContent=start===old.length && start===now.length?'No changes.':
  `Changed block starting at line ${start+1}\n`+old.slice(start,endOld).map(l=>'- '+l).concat(now.slice(start,endNew).map(l=>'+ '+l)).join('\n');
 controls();
}
// Performs the update xml operation.
function updateXml() { $('xml').value=new XMLSerializer().serializeToString(doc); changed(); }
// Performs the field operation.
function field(parent,element,key,targets) {
 const wrapper=document.createElement('label'); wrapper.append(label(key));
 const input=document.createElement(targets?'select':'input');
 if(targets) for(const value of [...new Set(['',element.getAttribute(key)||'',...targets])]) input.add(new Option(value||'(empty)',value));
 input.value=element.getAttribute(key)||'';
 input.addEventListener('change',()=> {element.setAttribute(key,input.value);updateXml(); if(key==='scheduleName'||key==='schedule') renderDiagram();});
 wrapper.append(input);parent.append(wrapper);
}
// Performs the render diagram operation.
function renderDiagram() {
 // Performs the branches operation.
 const branches=[...doc.documentElement.children].filter(e=>e.tagName==='schedule');
 $('diagram').replaceChildren();
 for(const [index,branch] of branches.entries()) {
  const b=document.createElement('button');b.className='node'+(String(index)===$('branch').value?' active':'');
  b.append(branch.getAttribute('scheduleName')+' · '+branch.getAttribute('label'));
  // Performs the small operation.
  const small=document.createElement('small');small.textContent='→ '+[...new Set([...branch.querySelectorAll('indicate')].map(e=>e.getAttribute('schedule')))].join(', ');b.append(small);
  b.onclick=()=>{$('branch').value=index;renderRules();};$('diagram').append(b);
 }
}
// Performs the render rules operation.
function renderRules() {
 // Performs the branches operation.
 const branches=[...doc.documentElement.children].filter(e=>e.tagName==='schedule');
 const branch=branches[Number($('branch').value)||0];$('rules').replaceChildren();renderDiagram();
 if(!branch) return;
 // Performs the targets operation.
 const targets=[...branches.map(e=>e.getAttribute('scheduleName')),'COMPLETE','INVALID','CONTRA','FINISHED'];
 for(const element of [branch,...branch.children]) {
  const section=document.createElement('div');section.className='rule';
  const title=document.createElement('h3');title.textContent=element===branch?'Branch':label(element.tagName);section.append(title);
  const fields=document.createElement('div');fields.className='fields';section.append(fields);
  for(const attr of element.attributes) field(fields,element,attr.name,attr.name==='schedule'?targets:null);
  $('rules').append(section);
 }
}
// Performs the render vaccine mappings operation.
function renderVaccineMappings() {
 $('vaccine-mappings').replaceChildren();
 for (const element of [...doc.documentElement.children].filter(e=>e.tagName==='vaccine')) {
  const section=document.createElement('div');section.className='fields rule';
  for(const attr of element.attributes) field(section,element,attr.name,null);
  $('vaccine-mappings').append(section);
 }
}
// Performs the render editor operation.
function renderEditor() {
 doc=parse(text()); const selected=$('branch').value;
 $('branch').replaceChildren();
 [...doc.documentElement.children].filter(e=>e.tagName==='schedule').forEach((e,i)=>$('branch').add(new Option(e.getAttribute('scheduleName')+' · '+e.getAttribute('label'),i)));
 if([...$('branch').options].some(o=>o.value===selected)) $('branch').value=selected;
 renderRules();renderVaccineMappings();changed();
}
// Performs the tree operation.
function tree(element) {
 const children=[...element.children];
 if(!children.length) return escape(element.textContent.trim());
 return '<table>'+children.filter(c=>c.textContent.trim()).map(c=>`<tr><th>${escape(label(c.tagName))}</th><td>${tree(c)}</td></tr>`).join('')+'</table>';
}
// Performs the render reference operation.
function renderReference() {
 const series=[...reference.querySelectorAll('antigenSupportingData > series')][Number($('series').value)||0];
 $('reference').innerHTML=series?tree(series):'No series found.';
 $('observations').innerHTML=[...reference.documentElement.children].filter(e=>e.tagName!=='series').map(e=>`<h3>${escape(label(e.tagName))}</h3>${tree(e)}`).join('');
}
// Performs the selected cases operation.
function selectedCases() {
 const scope=$('scope').value, number=$('case-number').value.trim().toLowerCase(),plan=$('test-plan').value.trim().toLowerCase();
 return (state?.cases||[]).filter(c=>(!plan||c.plan.toLowerCase()===plan)&&(scope==='all'||scope==='relevant'&&c.relevant||scope==='case'&&c.uid.toLowerCase()===number));
}
// Performs the populate plans operation.
function populatePlans() {
 const selected=$('test-plan').value;
 const plans=new Map();
 for(const c of state.cases) plans.set(c.plan,c.planName||c.plan);
 $('test-plan').replaceChildren(new Option('All test plans',''));
 for(const [id,name] of [...plans].sort((a,b)=>a[1].localeCompare(b[1])||a[0].localeCompare(b[0]))) {
  $('test-plan').add(new Option(name===id?id:`${name} (${id})`,id));
 }
 if(plans.has(selected)) $('test-plan').value=selected;
}
// Performs the render selection operation.
function renderSelection() {
 $('case-number-label').hidden=$('scope').value!=='case';
 $('case-numbers').replaceChildren();
 for(const uid of [...new Set((state?.cases||[]).map(c=>c.uid))]) $('case-numbers').append(new Option(uid,uid));

 $('selection-count').textContent=`${selectedCases().length} matching cases`;
}
// Performs the api operation.
async function api(action) {
 const response=await fetch('schedule-workbench/'+action,{method:'POST',headers:{'Content-Type':'application/json','X-Workbench-Token':state.token},body:JSON.stringify({group:state.group.id,xml:text(),revision:state.revision,scope:$('scope').value,caseNumber:$('case-number').value.trim(),plan:$('test-plan').value.trim()})});
 const result=await response.json();if(!response.ok) throw Error(result.error||'Request failed');return result;
}
// Performs the load operation.
async function load(groupId=state?.group?.id||new URLSearchParams(location.search).get('group')||'varicella') {
 if(state && text()!==baseline && !window.confirm('Discard this unsaved draft and reload the source?')) return;
 busy=true;controls();
 try {
  const response=await fetch('schedule-workbench/?group='+encodeURIComponent(groupId),{cache:'no-store'});
  if(!response.ok) throw Error('Start the IDE development server to use this local workbench.');
  state=await response.json();
  $('vaccine-group').replaceChildren(...state.groups.map(g=>new Option(g.name,g.id)));$('vaccine-group').value=state.group.id;
  $('workbench-title').textContent=state.group.name+' workbench';document.title=state.group.name+' workbench - LoneStar';
  $('scope').querySelector('[value="relevant"]').textContent='Relevant to '+state.group.name;
  $('schedule-view').href='schedules/'+state.group.id+'.html';
  $('comparison-description').textContent='Both runs use current source XML. Only '+state.group.name+' changes in the candidate bundle.';
  $('group-notes').textContent=state.group.notes;
  const url=new URL(location.href);url.searchParams.set('group',state.group.id);history.replaceState(null,'',url);
  populatePlans(); renderSelection(); baseline=state.xml.replace(/\r\n?/g,'\n');$('xml').value=baseline;
  reference=parse(state.referenceXml);$('series').replaceChildren();
  reference.querySelectorAll('antigenSupportingData > series').forEach((s,i)=>$('series').add(new Option(s.querySelector('seriesName').textContent,i)));
  $('provenance').textContent=JSON.stringify(state.manifest,null,2);
  comparison=null;testedXml=null;$('comparison-scope').textContent='No comparison yet.';$('previous-page').disabled=true;$('next-page').disabled=true;$('metrics').replaceChildren();$('results').textContent='Run a comparison to inspect outcomes before saving.';
  renderEditor();renderReference();message('Loaded saved '+state.group.name+' XML and CDC supporting data 4.66.');
 } catch(e) {message(e.message,true);} finally {busy=false;controls();}
}
// Performs the table operation.
function table(rows, columns) {
 if(!rows?.length)return '<p>No records.</p>';
 return '<div class="table-scroll"><table><thead><tr>'+columns.map(([key,title])=>`<th>${escape(title)}</th>`).join('')+'</tr></thead><tbody>'+rows.map(row=>'<tr>'+columns.map(([key])=>`<td>${escape(row[key]||'-')}</td>`).join('')+'</tr>').join('')+'</tbody></table></div>';
}
// Performs the outcome operation.
function outcome(result, input) {
 if(result.error)return `<p class="error">${escape(result.error)}</p>`;
 // Performs the focus operation.
 const focus=result.forecasts.filter(f=>f.group.toLowerCase()===state.group.name.toLowerCase());
 const primary=$('scope').value==='relevant' && focus.length?focus:result.forecasts;
 const forecasts=table(primary,[['group','Group'],['status','Status'],['dose','Dose'],['earliest','Earliest'],['recommended','Recommended'],['pastDue','Past due']]);
 // Performs the differences operation.
 const differences=result.differences.length?'<ul>'+result.differences.map(d=>`<li>${escape(d)}</li>`).join('')+'</ul>':'<p>Supplied forecast expectations match.</p>';
 return forecasts+differences+`<details><summary>Dose evaluations (${result.evaluations.length})</summary>${table(result.evaluations,[['cvx','CVX'],['date','Date'],['status','Status'],['reason','Reason'],['schedule','Branch'],['dose','Dose']])}</details><details><summary>All engine output JSON</summary><pre>${escape(JSON.stringify(result,null,2))}</pre></details>`;
}
// Performs the render results operation.
function renderResults() {
 if(!comparison)return;
 const query=$('search').value.toLowerCase(),filter=$('filter').value;
 // Performs the rows operation.
 const rows=comparison.cases.filter(c=>`${c.uid} ${c.plan} ${c.planName||c.input?.testPlanName||''} ${c.title}`.toLowerCase().includes(query)).filter(c=>filter==='all'||filter==='changed'&&c.changed||filter==='regression'&&c.before.status==='pass'&&c.after.status!=='pass'||filter==='improved'&&c.before.status!=='pass'&&c.after.status==='pass'||filter==='error'&&c.after.status==='error');
 resultPage=Math.max(0,Math.min(resultPage,Math.ceil(rows.length/40)-1));
 $('previous-page').disabled=resultPage===0; $('next-page').disabled=(resultPage+1)*40>=rows.length;
 $('result-count').textContent=`${rows.length} matching cases - ${rows.length?resultPage*40+1:0}-${Math.min(rows.length,(resultPage+1)*40)}`;
 $('results').innerHTML=rows.slice(resultPage*40,(resultPage+1)*40).map(c=>`<details class="case"><summary>${c.changed?'● Changed · ':''}${escape(c.planName||c.input?.testPlanName||c.plan)} (${escape(c.plan)}) / ${escape(c.uid)} · ${escape(c.before.status)} → ${escape(c.after.status)}<br>${escape(c.title)}</summary><details><summary>Patient history and expectations</summary><pre>${escape(JSON.stringify(c.input,null,2))}</pre></details><div class="outcomes"><div><h3>Saved</h3>${outcome(c.before,c.input)}</div><div><h3>Draft</h3>${outcome(c.after,c.input)}</div></div></details>`).join('') || 'No matching cases.';
}
// Performs the action operation.
async function action(kind) {
 busy=true;controls(); message(kind==='compare'?`Comparing ${selectedCases().length} cases against saved and draft ${state.group.name} schedules...`:'Working...');
 try {
  parse(text());
  if(kind==='compare'&&!selectedCases().length) throw Error('No matching cases. Check the exact case number and optional test plan.');
  const result=await api(kind);
  if(kind==='compare') {
   comparison=result;testedXml=text();resultPage=0;
   $('comparison-scope').textContent=`Latest comparison: ${result.total} cases - ${result.selection}`;
   $('metrics').innerHTML=[['total','Cases'],['changed','Changed'],['regressions','Regressions'],['improvements','Improvements'],['errors','Draft errors']].map(([key,name])=>`<div class="metric"><span>${name}</span><strong>${result[key]}</strong></div>`).join('');
   renderResults();message(`Comparison complete. ${result.total} cases (${result.selection}). ${result.regressions} previously passing cases now mismatch or error. Review results before saving.`);
  } else if(kind==='save') {baseline=text();state.revision=result.revision;changed();message(result.message);}
  else message(result.message);
 }catch(e){message(e.message,true);}finally{busy=false;controls();}
}
// Performs the download operation.
function download(name,content,type) {const url=URL.createObjectURL(new Blob([content],{type}));const a=document.createElement('a');a.href=url;a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}
$('xml').addEventListener('input',changed);
$('xml').addEventListener('change',()=>{try{renderEditor();}catch(e){message(e.message,true);}});
$('branch').onchange=renderRules;$('series').onchange=renderReference;
for(const kind of ['validate','compare','save']) $(kind).onclick=()=>action(kind);
for(const id of ['scope','case-number','test-plan']) $(id).addEventListener('input',renderSelection);
$('vaccine-group').onchange=()=>{const id=$('vaccine-group').value;$('vaccine-group').value=state?.group?.id||'varicella';load(id);};
$('reload').onclick=()=>load();$('download').onclick=()=>download(state.group.id+'-draft.xml',text(),'application/xml');
$('results-download').onclick=()=>download(state.group.id+'-comparison.json',JSON.stringify(comparison,null,2),'application/json');
$('search').oninput=()=>{resultPage=0;renderResults();};$('filter').onchange=()=>{resultPage=0;renderResults();};
$('previous-page').onclick=()=>{resultPage--;renderResults();};$('next-page').onclick=()=>{resultPage++;renderResults();};
window.addEventListener('beforeunload',event=>{if(state&&text()!==baseline){event.preventDefault();event.returnValue='';}});
load();
})();
