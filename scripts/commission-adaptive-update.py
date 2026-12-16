"""ADAPT-006 exact stock232 Java-only manager install/resume/readback.

Never restarts, edits Core/INI, seeds installed files or retries an uncertain
install. The saved job receipt must be inspected/resumed after a timeout.
"""
import argparse,hashlib,importlib.util,json,re,shlex,time
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
web=ROOT.parent.parent / 'projects/opensagetv-vibe-WebClient-Plugin'
if not web.is_dir():web=ROOT.parent/'web-client-plugin'
s=importlib.util.spec_from_file_location('commission',web/'scripts/commission-mobile.py')
C=importlib.util.module_from_spec(s);s.loader.exec_module(C)
p=argparse.ArgumentParser();p.add_argument('action',choices=('install','verify'))
p.add_argument('--expected-version',required=True);a=p.parse_args()
if not re.fullmatch(r'0\.1\.36\.\d{8}\.\d{6}',a.expected_version):p.error('Exact inspected development version required')
cfg=C.configuration();out=(ROOT.parent.parent / 'workspace/opensagetv-vibe-FFmpeg-Plugin/tmp/active/ADAPT-006');out.mkdir(parents=True,exist_ok=True)
receipt=out/('deployment-'+a.expected_version+'.json')
r=json.loads(receipt.read_text()) if receipt.exists() else {'version':a.expected_version,'loaded':False}
def core(action,**kw):return C.request(cfg,'/v1/control',dict(action=action,**kw),mcp=True)
def snapshot():
 with C.ssh(cfg) as ssh:
  name=shlex.quote(cfg['unraid_container_name'])
  if cfg['unraid_container_name']!='sagetv-vibe-server-u26-gpu-j11':raise RuntimeError('Exact stock232 required')
  stock=C.remote(ssh,'docker exec -w /opt/sagetv/server '+name+' sha256sum -c /usr/local/share/sagetv-stock/protected.sha256')
  if stock.count(': OK')!=20:raise RuntimeError('Stock verification failed')
  unchanged=C.remote(ssh,'docker exec '+name+' sha256sum /opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/ffmpeg_MIM /opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/ffmpeg.real /opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/ffprobe /opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/ffmpeg.real.ini')
  jar=C.remote(ssh,'docker exec '+name+' sha256sum /opt/sagetv/server/JARs/SageTVFFmpegPlugin.jar').split()[0]
  return dict(stockVerified=20,nativeAndIni=unchanged,jarSha256=jar)
try:
 if a.action=='install':
  if 'jobId' not in r:
   if receipt.exists():raise RuntimeError('Uncertain previous submission; inspect server job, never replay')
   r['beforeActivity']=C.activity(cfg)
   if not r['beforeActivity'].get('safeToRestart'):raise RuntimeError('Preserve active viewers/recordings')
   r['before']=snapshot()
   info=core('plugin.inspect',plugin_id='sagetvffmpegpluginlinux',refresh='true')
   if info.get('version')!=a.expected_version or not info.get('compatible'):raise RuntimeError('Catalog version/compatibility changed')
   r['submissionPending']=True;receipt.write_text(json.dumps(r,indent=2))
   job=core('plugin.install',plugin_id=info['pluginId'],expected_version=info['version'],catalog_checkpoint=info['catalogCheckpoint'],confirm='true')
   r['jobId']=job['jobId'];receipt.write_text(json.dumps(r,indent=2))
  else:job=core('plugin.install_status',job_id=r['jobId'])
  deadline=time.monotonic()+180
  while not job.get('terminal'):
   if time.monotonic()>deadline:raise RuntimeError('Poll original job; no install replay')
   time.sleep(2);job=core('plugin.install_status',job_id=r['jobId'])
  r['job']=job
  if job['phase'] not in ('complete','restart_required'):raise RuntimeError('Manager install failed')
 else:
  r['after']=snapshot();r['installed']=core('plugin.inspect',plugin_id='sagetvffmpegpluginlinux')
  if r['installed'].get('installedVersion')!=a.expected_version:raise RuntimeError('Installed version differs')
  expected=hashlib.sha256((ROOT/'../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar').read_bytes()).hexdigest()
  if r['after']['jarSha256']!=expected or r['after']['nativeAndIni']!=r['before']['nativeAndIni']:raise RuntimeError('Installed Java/native/INI mismatch')
  r['afterActivity']=C.activity(cfg);r['loaded']=True
finally:
 receipt.write_text(json.dumps(r,indent=2))
 print(json.dumps({k:r[k] for k in ('version','jobId','loaded','job','afterActivity') if k in r}),flush=True)
