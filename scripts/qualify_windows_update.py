"""MIM-WIN-003 normal-manager update; no Core/INI replacement or job replay."""
import argparse,importlib.util,io,hashlib,json,time,zipfile,tomllib,re,struct
from pathlib import Path
import xml.etree.ElementTree as ET
import paramiko
def module(name,file):
 s=importlib.util.spec_from_file_location(name,Path(__file__).with_name(file));m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
rootPath=Path('C:/TMP_SAGETV_DOCKER')
m=rootPath/'projects/opensagetv-vibe-ffmpeg-mim/code/mim/tests/windows_qualification.py'
spec=importlib.util.spec_from_file_location('windows',m);w=importlib.util.module_from_spec(spec);spec.loader.exec_module(w)
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--run-windows172',action='store_true',help='Same pinned226 host, RTX2060 returned at172; FFMPEG-WIN-004 only')
args=parser.parse_args()
enrolled_configuration=w.configuration
def target_configuration():
 cfg=enrolled_configuration()
 if args.run_windows172:
  cfg['host']='192.168.10.172'
  current=tomllib.loads((rootPath/'workspace/opensagetv-vibe-android-client/persistent/config/firetv.toml').read_text(encoding='utf-8'))['servers']['windows_amd']
  assert current['address']==cfg['host'] and current.get('stock') is True,'Current native host credential enrollment required'
  cfg['core_mcp_token']=current['core_mcp_token']
 return cfg
w.configuration=target_configuration
host=w.configuration()['host'];task='FFMPEG-WIN-004' if args.run_windows172 else 'FFMPEG-WIN-003'
from types import SimpleNamespace
from urllib.request import Request,build_opener,ProxyHandler
from urllib.parse import urlencode
def call(action,**values):
 cfg=w.configuration();values={'action':action,**{k:str(v).lower() if isinstance(v,bool) else str(v) for k,v in values.items()}}
 request=Request('http://'+host+':8270/v1/control',data=urlencode(values).encode(),headers={'Authorization':'Bearer '+cfg['core_mcp_token']})
 with build_opener(ProxyHandler({})).open(request,timeout=150) as response:result=json.load(response)
 assert result.get('ok'),result
 return result
c=SimpleNamespace(ROOT=rootPath,connect=lambda:w.connect(w.configuration()),powershell=w.powershell)
api=SimpleNamespace(call=call,configuration=w.configuration)
root=c.ROOT;home='C:/Program Files/SageTV/SageTV';stamp=time.strftime('%Y%m%d.%H%M%S',time.gmtime())
properties=dict(line.split('=',1) for line in (root/'projects/opensagetv-vibe-FFmpeg-Plugin/release.properties').read_text().splitlines() if '=' in line)
version=properties['PLUGIN_VERSION'].strip()+'.'+stamp
out=root/'workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/active'/task/('manager-update-'+stamp+'.json');out.parent.mkdir(parents=True,exist_ok=True)
r={'task':task,'server':host,'version':version,'passed':False,'packages':[]}
def save():out.write_text(json.dumps(r,indent=2)+'\n')
def idle():
 d=api.call('server.activity');assert d.get('safeToRestart') is True and all(d[k]==0 for k in ('recordingCount','uiContextCount','connectedClientCount')),d
 return d
def state():
 t=c.connect()
 try:
  code,o,e=c.powershell(t,r"""$r='C:\Program Files\SageTV\SageTV'; $p=Join-Path $r 'plugins\SageTVFFmpegPlugin\runtime'; @{stock=@(Get-ChildItem -LiteralPath $r -File | Where-Object {$_.Extension -in @('.exe','.dll','.jar')} | ForEach-Object {@{name=$_.Name;sha256=(Get-FileHash -LiteralPath $_.FullName).Hash.ToLower()}}); ini=(Get-FileHash -LiteralPath (Join-Path $p 'ffmpeg.real.ini')).Hash.ToLower(); engines=@(Get-ChildItem -LiteralPath $p -File | Where-Object {$_.Name -in @('ffmpeg.real.exe','ffprobe.exe')} | ForEach-Object {@{name=$_.Name;sha256=(Get-FileHash -LiteralPath $_.FullName).Hash.ToLower()}}); processes=@(Get-CimInstance Win32_Process | Where-Object {$_.Name -in @('ffmpeg.real.exe','ffmpeg_MIM.exe')} | Select-Object ProcessId,CreationDate)} | ConvertTo-Json -Depth 6 -Compress""")
  assert code==0,e;d=json.loads(o);values={v['name']:v['sha256'] for v in d['stock']};base=api.configuration()['stock_hashes']
  # The separate native engine's canonical filename is ffmpeg.real.exe.
  code,engine_json,e=c.powershell(t,r"""$p='C:\Program Files\SageTV\SageTV\plugins\SageTVFFmpegPlugin\runtime'; @{engines=@('ffmpeg.real.exe','ffprobe.exe')|ForEach-Object {@{name=$_;sha256=(Get-FileHash -LiteralPath (Join-Path $p $_)).Hash.ToLower()}}; processes=@(Get-CimInstance Win32_Process|Where-Object {$_.Name -in @('ffmpeg.real.exe','ffmpeg_MIM.exe')}|Select-Object ProcessId,CreationDate)}|ConvertTo-Json -Depth 5 -Compress""")
  assert code==0,e;d.update(json.loads(engine_json))
  assert all(values.get(k)==v for k,v in base.items() if k!='SageTVTranscoder.exe'),'Protected stock bytes changed'
  assert values['ffmpeg.exe']==base['SageTVTranscoder.exe'];assert not d['processes'],'Encoder active';return d
 finally:t.close()
def payload(entries):
 b=io.BytesIO()
 with zipfile.ZipFile(b,'w',zipfile.ZIP_DEFLATED) as z:
  for name,data in entries:z.writestr(name,data)
 return b.getvalue()
try:
 if args.run_windows172:
  t=c.connect()
  try:
   code,gpu,e=c.powershell(t,"& nvidia-smi.exe --query-gpu=name,uuid,driver_version --format=csv,noheader; exit $LASTEXITCODE")
   assert code==0 and 'RTX 2060' in gpu,'Exact returned NVIDIA GPU required';r['gpu']=gpu.strip()
  finally:t.close()
 r['beforeActivity']=idle();r['before']=state();save()
 ff=root/'projects/opensagetv-vibe-FFmpeg-Plugin';jar=(ff/'dist/dev/SageTVFFmpegPlugin.jar').read_bytes();launcher=(ff/'dist/dev/SageTVTranscoder.exe').read_bytes()
 expected_launcher='721d920cb27b22ee5377f41bb34f92e401ae621b5f3aa272070b37b6783a3a5b' if args.run_windows172 else '9461318d849c037659c18766ec6848f17bbc2e47dce17526dd3e2d511e80f989'
 assert hashlib.sha256(launcher).hexdigest()==expected_launcher,'Unrelated launcher bytes refused'
 current_launcher=next(v['sha256'] for v in r['before']['stock'] if v['name']=='SageTVTranscoder.exe')
 assert current_launcher in (expected_launcher,api.configuration()['stock_hashes']['SageTVTranscoder.exe']),'Unrecognized launcher state'
 with zipfile.ZipFile(io.BytesIO(jar)) as z:
  assert not any(n.startswith('sage/') for n in z.namelist())
  implementation=re.search(r'public static final String VERSION = "([0-9.]+)";', (ff/'src/main/java/org/opensagetv/vibe/ffmpeg/SageTVFFmpegPlugin.java').read_text()).group(1)
  value=implementation.encode('ascii')
  assert b'\x01'+struct.pack('>H',len(value))+value in z.read('org/opensagetv/vibe/ffmpeg/SageTVFFmpegPlugin.class'),'Stale dev JAR implementation; use the canonical builder first'
  r['providerImplementationVersion']=implementation
 mim=root/'projects/opensagetv-vibe-ffmpeg-mim'
 mim_version=next(line.split('=',1)[1].strip() for line in (mim/'release.properties').read_text().splitlines() if line.startswith('VERSION='))
 assert __import__('re').fullmatch(r'0\.4\.[0-9]+',mim_version)
 runtime=mim/('output/plugin/OpenSageTVVibeMIMRuntimeWindowsx64-'+mim_version+'.zip');assert runtime.is_file()
 # The stock manager removes obsolete package-owned files during update.
 # Retain the unchanged system launcher package, including its canonical copy.
 packages=[('JAR',task+'-jar-'+version+'.zip',payload([('SageTVFFmpegPlugin.jar',jar)])),('System',task+'-launcher-'+version+'.zip',payload([('SageTVTranscoder.exe',launcher),('plugins/SageTVFFmpegPlugin/launcher/SageTVTranscoder.exe',launcher)])),('System',runtime.name+'-'+stamp+'.zip',runtime.read_bytes())]
 t=c.connect()
 try:
  s=paramiko.SFTPClient.from_transport(t);catalogpath=home+'/SageTVPluginsDev.xml'
  with s.open(catalogpath,'rb') as f:original=f.read()
  catalog=ET.fromstring(original);entry=next(e for e in catalog if e.findtext('Identifier')=='SageTVFFmpegPluginWinx64');entry.find('Version').text=version
  for p in list(entry.findall('Package')):entry.remove(p)
  for kind,name,data in packages:
   path='C:/ProgramData/OpenSageTVVibe/commissioning/STOCK-010/'+name
   try:s.stat(path);raise RuntimeError('Existing staging package; inspect first')
   except FileNotFoundError:pass
   with s.open(path,'wb') as f:f.set_pipelined(True);f.write(data)
   p=ET.SubElement(entry,'Package');ET.SubElement(p,'PackageType').text=kind;ET.SubElement(p,'Location').text='file:/'+path;ET.SubElement(p,'MD5').text=hashlib.md5(data).hexdigest()
   r['packages'].append({'name':name,'sha256':hashlib.sha256(data).hexdigest(),'size':len(data)})
  with s.open(catalogpath,'rb') as f:assert f.read()==original,'Concurrent catalog change'
  with s.open(catalogpath,'wb') as f:f.write(ET.tostring(catalog,encoding='utf-8',xml_declaration=True))
 finally:t.close()
 r['jarSha256']=hashlib.sha256(jar).hexdigest();save()
 r['inspect']=api.call('plugin.inspect',plugin_id='SageTVFFmpegPluginWinx64',refresh=True);assert r['inspect']['version']==version and r['inspect']['installed'];idle()
 r['job']=api.call('plugin.install',plugin_id='SageTVFFmpegPluginWinx64',expected_version=version,catalog_checkpoint=r['inspect']['catalogCheckpoint'],confirm=True);save()
 end=time.monotonic()+180
 while not r['job']['terminal']:
  time.sleep(2);r['job']=api.call('plugin.install_status',job_id=r['job']['jobId']);save();assert time.monotonic()<end,'Poll saved job; never resubmit'
 assert r['job']['phase'] in ('complete','restart_required'),r['job'];r['restartGuard']=idle();assert state()['ini']==r['before']['ini'];save()
 t=c.connect()
 try:
  code,o,e=c.powershell(t,"Stop-Service SageTV64; (Get-Service SageTV64).WaitForStatus('Stopped',[TimeSpan]::FromSeconds(40)); Start-Service SageTV64",timeout=90);assert code==0,e
 finally:t.close()
 end=time.monotonic()+100
 while True:
  try:
   r['installed']=api.call('plugin.inspect',plugin_id='SageTVFFmpegPluginWinx64');assert r['installed']['installedVersion']==version;break
  except Exception:
   if time.monotonic()>end:raise
   time.sleep(2)
 r['after']=state();assert r['after']['ini']==r['before']['ini'] and r['after']['engines']==r['before']['engines'];r['passed']=True
except Exception as e:r['error']=str(e)[:2500];raise
finally:save();print('REPORT '+str(out),flush=True)
