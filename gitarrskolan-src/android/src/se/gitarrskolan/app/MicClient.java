package se.gitarrskolan.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;

/* Ger sidan tillgång till mikrofonen (stämmaren, ackordkollen, rytmspelet) efter att användaren sagt ja. */
class MicClient extends WebChromeClient {
    private final MainActivity a;
    MicClient(MainActivity a) { this.a = a; }

    @Override public void onPermissionRequest(PermissionRequest req) {
        boolean audio = false;
        for (String r : req.getResources()) if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) audio = true;
        if (!audio) { req.deny(); return; }
        if (a.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            req.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
        } else {
            a.pending = req;
            a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 2);
        }
    }
}
