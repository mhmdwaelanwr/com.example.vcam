"""Host-JDK regression test for optional callback registration (not an Android runtime test)."""
from pathlib import Path
import subprocess
import tempfile

root = Path(__file__).resolve().parents[1]
source = (root / 'app/src/main/java/com/example/vcam/HookMain.java').read_text(encoding='utf-8')
start = source.index('private void process_camera2Session_callback(')
opening = source.index('{', start)
depth = 1
end = opening + 1
while depth:
    depth += (source[end] == '{') - (source[end] == '}')
    end += 1
method = source[start:end]
fixture = '''package com.example.vcam;
import java.util.*;
public class CallbackRegression {
    private final DecodeGuards.ClassRegistry sessionCallbackHooks = new DecodeGuards.ClassRegistry();
    static class CameraCaptureSession {
        static abstract class StateCallback {
            public abstract void onConfigured(CameraCaptureSession session);
            public abstract void onConfigureFailed(CameraCaptureSession session);
            public void onClosed(CameraCaptureSession session) {}
        }
    }
    static class XC_MethodHook {
        static class MethodHookParam { Object[] args; }
        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {}
    }
    static class XposedBridge { static void log(String message) {} }
    static class XposedHelpers {
        static final List<String> hooks = new ArrayList<>();
        static void findAndHookMethod(Class<?> type, String name, Class<?> arg, XC_MethodHook hook) {
            try { type.getDeclaredMethod(name, arg); }
            catch (NoSuchMethodException e) { throw new NoSuchMethodError(name); }
            hooks.add(name);
        }
    }
    static class InheritedClose extends CameraCaptureSession.StateCallback {
        public void onConfigured(CameraCaptureSession session) {}
        public void onConfigureFailed(CameraCaptureSession session) {}
    }
    static class DeclaredClose extends CameraCaptureSession.StateCallback {
        public void onConfigured(CameraCaptureSession session) {}
        public void onConfigureFailed(CameraCaptureSession session) {}
        public void onClosed(CameraCaptureSession session) {}
    }
    static void check(List<String> expected) {
        if (!expected.equals(XposedHelpers.hooks)) throw new AssertionError(XposedHelpers.hooks);
        XposedHelpers.hooks.clear();
    }
    public static void main(String[] args) {
        CallbackRegression sut = new CallbackRegression();
        sut.process_camera2Session_callback(null);
        check(Collections.emptyList());
        sut.process_camera2Session_callback(new InheritedClose());
        check(Arrays.asList("onConfigureFailed", "onConfigured"));
        sut.process_camera2Session_callback(new DeclaredClose());
        check(Arrays.asList("onConfigureFailed", "onConfigured", "onClosed"));
        sut.process_camera2Session_callback(new DeclaredClose());
        check(Collections.emptyList());
        System.out.println("PASS: null, inherited onClosed, declared onClosed, duplicate callback");
    }
''' + method + '\n}\n'
with tempfile.TemporaryDirectory() as tmp:
    path = Path(tmp) / 'CallbackRegression.java'
    path.write_text(fixture, encoding='utf-8')
    subprocess.run(['javac', '-encoding', 'UTF-8', '-d', tmp, str(path), str(root / 'app/src/main/java/com/example/vcam/DecodeGuards.java')], check=True)
    subprocess.run(['java', '-cp', tmp, 'com.example.vcam.CallbackRegression'], check=True)
