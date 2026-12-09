#!/usr/bin/env python3
"""Read-only stock232 idle capability-query comparison across old30s expiry."""
import argparse,importlib.util,json,shlex,time
from urllib.request import urlopen
from pathlib import Path
parser=argparse.ArgumentParser();parser.add_argument('--output',type=Path,required=True);args=parser.parse_args()
assert not args.output.exists();args.output.parent.mkdir(parents=True,exist_ok=True)
spec=importlib.util.spec_from_file_location('commission','/workspace/web-client-plugin/scripts/commission-mobile.py');c=importlib.util.module_from_spec(spec);spec.loader.exec_module(c);cfg=c.configuration();assert cfg['address']=='192.168.10.232'
r={'passed':False,'readOnly':True,'intervalSeconds':31.1,'samples':[]}
try:
 r['activityBefore']=c.activity(cfg);assert r['activityBefore'].get('safeToRestart') is True
 with c.ssh(cfg) as ssh:
  command='docker exec '+shlex.quote(cfg['unraid_container_name'])+' grep -c "mim-start version=" /opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/ffmpeg.real.log'
  def count():return int(c.remote(ssh,command).strip())
  r['beforeNativeStarts']=count()
  for index in range(2):
   if index:time.sleep(31.1)
   start=time.monotonic()
   with urlopen('http://192.168.10.232:31910/v1/capabilities',timeout=15) as response:capabilities=json.load(response)
   assert isinstance(capabilities.get('mimDirect'),dict)
   r['samples'].append({'queryWallMs':round(1000*(time.monotonic()-start),3),'nativeStarts':count()})
  r['nativeStartsDuringComparison']=r['samples'][-1]['nativeStarts']-r['beforeNativeStarts']
 r['activityAfter']=c.activity(cfg);assert r['activityAfter'].get('safeToRestart') is True;r['passed']=True
finally:args.output.write_text(json.dumps(r,indent=2)+'\n')
print(json.dumps(r))
