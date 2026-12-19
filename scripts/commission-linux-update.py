#!/usr/bin/env python3
"""Install one staged exact Linux plugin via general MCP, then guarded232 restart.

Never copies installed JARs, edits plugin state or retries ordered installation.
After an interrupted run inspect installed state/job before another invocation.
"""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import shlex
import time


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--version',required=True);parser.add_argument('--output',type=Path,required=True)
    parser.add_argument('--verify-only',action='store_true',help='Read-only installed bytes/activity/producer audit; never reinstall')
    args=parser.parse_args()
    if args.output.exists():raise SystemExit('Unique output receipt required')
    args.output.parent.mkdir(parents=True,exist_ok=True)
    root=Path(__file__).resolve().parents[1]
    web=root.parent/'opensagetv-vibe-WebClient-Plugin'
    if not web.is_dir():web=Path('/workspace/web-client-plugin')
    spec=importlib.util.spec_from_file_location('commission',web/'scripts/commission-mobile.py')
    c=importlib.util.module_from_spec(spec);spec.loader.exec_module(c);cfg=c.configuration()
    assert cfg['address']=='192.168.10.232'
    plugin='SageTVFFmpegPluginLinux';report={'passed':False}
    def request(action,**values):return c.request(cfg,'/v1/control',dict(action=action,**values),mcp=True)
    with c.ssh(cfg) as ssh:
        container=shlex.quote(cfg['unraid_container_name'])
        protect='docker exec -w /opt/sagetv/server '+container+' sha256sum -c .sagetv-gpu-stock/protected.sha256'
        runtime='/opt/sagetv/server/plugins/SageTVFFmpegPlugin/runtime/'
        unchanged=[runtime+name for name in ('ffmpeg.real','ffprobe','ffmpeg.real.ini','ffmpeg.real.ini.default')]
        hashes='docker exec '+container+' sha256sum '+' '.join(map(shlex.quote,unchanged))
        try:
            report['activityBefore']=c.activity(cfg);assert report['activityBefore'].get('safeToRestart') is True
            report['protectedBefore']=c.remote(ssh,protect).count(': OK');assert report['protectedBefore']==20
            report['unchangedBefore']=c.remote(ssh,hashes)
            if args.verify_only:
                report['readOnly']=True
                report['installed']=request('plugin.inspect',plugin_id=plugin)
                assert report['installed']['installedVersion']==args.version
                report['mimStatus']=json.loads(c.remote(ssh,'docker exec '+container+' '+runtime+'ffmpeg_MIM --mim-status'))
                assert report['mimStatus'].get('activeJobs')==[]
                report['processes']=c.remote(ssh,'docker exec '+container+' ps -eo comm').splitlines()
                assert not any(name.strip() in ('ffmpeg','ffmpeg.real','ffmpeg_MIM','SageTVTranscoder') for name in report['processes'])
                root=Path(__file__).resolve().parents[1]
                candidates={runtime+'ffmpeg_MIM':root.parent.parent/'workspace/opensagetv-vibe-ffmpeg-mim/output/linux-x64/ffmpeg_MIM',
                    '/opt/sagetv/server/JARs/SageTVFFmpegPlugin.jar':root / '../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar'}
                actual=c.remote(ssh,'docker exec '+container+' sha256sum '+' '.join(map(shlex.quote,candidates)))
                report['installedBytes']={line.split()[1]:line.split()[0] for line in actual.splitlines()}
                for path,source in candidates.items():
                    assert report['installedBytes'][path]==hashlib.sha256(source.read_bytes()).hexdigest()
                report['runtimeSiteControl']=request('plugin.config_get',plugin_id=plugin,setting='stdinctrl.runtime_bitrate_control')['value']
                assert report['runtimeSiteControl']=='false','Restore original test-only control policy'
                from urllib.request import urlopen
                with urlopen('http://192.168.10.232:31910/v1/capabilities',timeout=10) as response:
                    report['directSessions']=json.load(response)['mimDirect']['activeSessions']
                assert report['directSessions']==0
                report['passed']=True
                return
            inspected=request('plugin.inspect',plugin_id=plugin,refresh='true');report['catalog']=inspected
            assert inspected['version']==args.version and inspected['compatible'] is True
            assert inspected.get('installedVersion')!=args.version,'Already installed; inspect instead of resubmitting'
            report['submitted']=True
            job=request('plugin.install',plugin_id=plugin,expected_version=args.version,
                        catalog_checkpoint=inspected['catalogCheckpoint'],confirm='true',activate='true')
            report['job']=job
            args.output.write_text(json.dumps(report,indent=2)+'\n')
            deadline=time.monotonic()+180
            while not job.get('terminal'):
                assert time.monotonic()<deadline,'Install still running; inspect this same job, do not resubmit'
                time.sleep(1);job=request('plugin.install_status',job_id=job['jobId']);report['job']=job
            assert job['phase'] in ('complete','restart_required'),job
            report['activityBeforeRestart']=c.activity(cfg)
            assert report['activityBeforeRestart'].get('safeToRestart') is True
            assert c.remote(ssh,protect).count(': OK')==20
            report['restartSubmitted']=True
            args.output.write_text(json.dumps(report,indent=2)+'\n')
            c.remote(ssh,'docker restart --time 20 '+container)
            deadline=time.monotonic()+120
            while True:
                try:
                    report['activityAfter']=c.activity(cfg)
                    if report['activityAfter'].get('ok'):break
                except Exception:pass
                assert time.monotonic()<deadline,'Readiness pending; no repeated restart'
                time.sleep(1)
            report['installed']=request('plugin.inspect',plugin_id=plugin)
            assert report['installed']['installedVersion']==args.version
            report['protectedAfter']=c.remote(ssh,protect).count(': OK');assert report['protectedAfter']==20
            report['unchangedAfter']=c.remote(ssh,hashes)
            assert report['unchangedAfter']==report['unchangedBefore']
            root=Path(__file__).resolve().parents[1]
            candidates={runtime+'ffmpeg_MIM':root.parent.parent/'workspace/opensagetv-vibe-ffmpeg-mim/output/linux-x64/ffmpeg_MIM',
                        '/opt/sagetv/server/JARs/SageTVFFmpegPlugin.jar':root / '../../workspace/opensagetv-vibe-FFmpeg-Plugin/output/dist/dev/SageTVFFmpegPlugin.jar'}
            actual=c.remote(ssh,'docker exec '+container+' sha256sum '+' '.join(map(shlex.quote,candidates)))
            report['installedBytes']={line.split()[1]:line.split()[0] for line in actual.splitlines()}
            for path,source in candidates.items():
                assert report['installedBytes'][path]==hashlib.sha256(source.read_bytes()).hexdigest()
            report['passed']=True
        finally:
            args.output.write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps({'passed':report['passed'],'version':args.version,'receipt':str(args.output)}))


if __name__=='__main__':main()
