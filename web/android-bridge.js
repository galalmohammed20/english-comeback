'use strict';
// Native bridge is available only in the bundled Android WebView.
if(window.AndroidComeback){
 const nativeClick=HTMLAnchorElement.prototype.click;
 HTMLAnchorElement.prototype.click=function(){
  if(this.download && /^(blob:|data:)/.test(this.href)){
   const name=this.download;
   fetch(this.href).then(r=>r.blob()).then(blob=>{
    const reader=new FileReader();
    reader.onload=()=>window.AndroidComeback.saveDownload(name,blob.type||'application/octet-stream',String(reader.result).split(',')[1]||'');
    reader.onerror=()=>alert('Cannot read download.');
    reader.readAsDataURL(blob);
   }).catch(()=>alert('Cannot create download.'));
   return;
  }
  return nativeClick.call(this);
 };
 window.print=()=>{
  const doc=document.getElementById('writing-print');
  const content=doc?doc.outerHTML:document.querySelector('main')?.innerHTML||'';
  const html='<!doctype html><html dir="'+document.documentElement.dir+'" lang="'+document.documentElement.lang+'"><meta charset="utf-8"><style>body{font:14pt Arial,sans-serif;color:#172c31;margin:30px;line-height:1.6}button,input,select,textarea,audio,nav,svg,.actions{display:none}h1,h2,h3{break-after:avoid}table{border-collapse:collapse;width:100%}td,th{border:1px solid #aaa;padding:5px}.card{break-inside:avoid;margin-bottom:12px}img{max-width:100px}</style><body>'+content+'</body></html>';
  window.AndroidComeback.printDocument(html);
 };
}
