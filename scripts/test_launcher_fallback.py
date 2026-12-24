"""Real bridge processes; disabled MIM must be selected out before execution."""
import os,subprocess,tempfile,hashlib,shutil,unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]

class LauncherFallback(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.stage=tempfile.TemporaryDirectory(prefix='vibe-launcher-')
  cls.cpp=Path(cls.stage.name)/'bridge'
  subprocess.run(['g++','-std=c++17','-O2',str(ROOT/'launcher/SageTVTranscoderLauncher.cpp'),'-o',str(cls.cpp)],check=True)
 @classmethod
 def tearDownClass(cls):cls.stage.cleanup()
 def test_shell_and_native_preflight_routing(self):
  cases=[('on','[general]\nenabled=true\n',None,23),
         ('off','[general]\nenabled=false\n',None,29),
         ('case_crlf','[ GENERAL ]\r\n Enabled = OFF\r\n',None,29),
         ('false_alias','[general]\nenabled=0\n',None,29),
         ('no_alias','[general]\nenabled=no\n',None,29),
         ('default','[logging]\nenabled=false\n',None,23),
         ('last_wins','[general]\nenabled=false\nenabled=true\n',None,23),
         ('unknown_matches_mim','[general]\nenabled=not-a-bool\n',None,23),
         ('missing',None,None,29),
         ('override','[general]\nenabled=true\n','[general]\nenabled=false\n',29)]
  for kind,bridge in [('shell',ROOT/'launcher/SageTVTranscoder'),('native',self.cpp)]:
   for label,ini,custom,expected in cases:
    for canonical in (False,True):
     with self.subTest(kind=kind,case=label,canonical=canonical),tempfile.TemporaryDirectory(prefix='vibe-launcher-case-') as temp:
      home=Path(temp);runtime=home/'plugins/SageTVFFmpegPlugin/runtime';runtime.mkdir(parents=True)
      mim=runtime/'ffmpeg_MIM';stock=home/'ffmpeg'
      for path,name,status in ((mim,'MIM',23),(stock,'STOCK',29)):
       path.write_text('#!/bin/sh\nprintf "%s\\n" '+name+' "$@"\nexit '+str(status)+'\n');path.chmod(0o755)
      if ini is not None:(runtime/'ffmpeg.real.ini').write_bytes(ini.encode())
      target=home/'plugins/SageTVFFmpegPlugin/launcher/SageTVTranscoder' if canonical else home/'SageTVTranscoder'
      target.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(bridge,target);target.chmod(0o755)
      env=dict(os.environ);env.pop('SAGETV_FFMPEG_MIM_INI',None)
      if custom is not None:
       override=home/'custom setting.ini';override.write_text(custom);env['SAGETV_FFMPEG_MIM_INI']=str(override)
      before=hashlib.sha256(stock.read_bytes()).hexdigest()
      result=subprocess.run([str(target),'-i','file with space.ts','-f','mpegts'],capture_output=True,text=True,env=env)
      self.assertEqual(expected,result.returncode,result.stderr)
      self.assertEqual(['MIM' if expected==23 else 'STOCK','-i','file with space.ts','-f','mpegts'],result.stdout.splitlines())
      self.assertEqual(before,hashlib.sha256(stock.read_bytes()).hexdigest())
      # A nonzero MIM result is propagated, never retried as a stock stream.
      if expected==23:self.assertNotIn('STOCK',result.stdout)
 def test_preserved_linux_stock_fallback(self):
  for kind,bridge in [('shell',ROOT/'launcher/SageTVTranscoder'),('native',self.cpp)]:
   with self.subTest(kind=kind),tempfile.TemporaryDirectory(prefix='vibe-preserved-ffmpeg-') as temp:
    home=Path(temp);runtime=home/'plugins/SageTVFFmpegPlugin/runtime';runtime.mkdir(parents=True)
    (runtime/'ffmpeg.real.ini').write_text('[general]\nenabled=false\n')
    preserved=home/'ffmpeg.original'
    preserved.write_text('#!/bin/sh\nprintf "STOCK\\n"\nexit 29\n');preserved.chmod(0o755)
    target=home/'SageTVTranscoder';shutil.copyfile(bridge,target);target.chmod(0o755)
    result=subprocess.run([str(target)],capture_output=True,text=True)
    self.assertEqual((29,'STOCK'),(result.returncode,result.stdout.strip()))

if __name__=='__main__':unittest.main()
