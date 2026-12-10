package io.github.zilinhero.zilinvchat;

import java.util.LinkedHashMap;
import java.util.Map;

/** Fixed-size, content-free process-local observations. No arbitrary strings are persisted. */
final class RuntimeProbe {
    enum Event {
        VOICE_REQUESTED, VOICE_DURATION_READY, VOICE_DURATION_FAILED, VOICE_PREFLIGHT_OK, VOICE_PREFLIGHT_FAILED,
        VOICE_RECORD_HOOK, VOICE_STATE_HOOK, VOICE_UPLOAD_HOOK, VOICE_GATE_BLOCKED, VOICE_CORE_INSTALLED,
        VOICE_LONG_PRESS_HOOK, VOICE_LONG_PRESS_HIT, VOICE_LONG_PRESS_VOICE_FOUND, VOICE_POPUP_HOOK, VOICE_PICKER_HOOK, VOICE_POPUP_MATCH, VOICE_SELECTION_FOUND,
        VOICE_MENU_READY, VOICE_NATIVE_MENU, VOICE_MENU_ERROR, VOICE_MENU_CLICK, VOICE_FAVORITE_REQUEST,
        VOICE_SELECTION_LOST, VOICE_BUSY, VOICE_SOURCE_MISSING, VOICE_SOURCE_CONVERSION_FAILED, VOICE_DURATION_MISSING,
        VOICE_SOURCE_READY, VOICE_PICKER_LAUNCHED, VOICE_PICKER_SELECTED, VOICE_PICKER_CANCELLED, VOICE_PICKER_FAILED,
        VOICE_CONTROLLER_FAILED, VOICE_RECORDER_STARTED, VOICE_UPLOAD_HIT, VOICE_PAYLOAD_SUBMITTED, VOICE_PAYLOAD_REJECTED,
        VOICE_UPLOAD_TIMEOUT, VOICE_FLOW_FAILED,
        REVOKE_DISCOVERY_STARTED, REVOKE_TARGET_MISSING, REVOKE_TARGET_FOUND, REVOKE_HOOK_INSTALLED, REVOKE_HOOK_FAILED,
        REVOKE_CALLBACK, REVOKE_SELF, REVOKE_UNKNOWN, REVOKE_BLOCKED,
        REVOKE_DB_MISSING, REVOKE_ORIGINAL_MISSING, REVOKE_QUERY_FAILED, REVOKE_TARGET_ID_MISSING, REVOKE_DIRECTION_UNVERIFIED,
        REVOKE_DB_READY, REVOKE_NOTICE_INSERTED, REVOKE_NOTICE_FAILED
    }
    private final int[] counts = new int[Event.values().length];
    private String voiceLast="not_observed", revokeLast="not_observed", revokeReason="not_observed";
    synchronized void record(Event event) {
        int i=event.ordinal(); if(counts[i]<1000000) counts[i]++;
        switch(event) {
            case VOICE_MENU_CLICK: case VOICE_FAVORITE_REQUEST: case VOICE_SELECTION_LOST: case VOICE_BUSY:
            case VOICE_SOURCE_MISSING: case VOICE_SOURCE_CONVERSION_FAILED: case VOICE_DURATION_MISSING: case VOICE_SOURCE_READY:
            case VOICE_PICKER_LAUNCHED: case VOICE_PICKER_SELECTED: case VOICE_PICKER_CANCELLED: case VOICE_PICKER_FAILED:
            case VOICE_CONTROLLER_FAILED: case VOICE_RECORDER_STARTED: case VOICE_UPLOAD_HIT: case VOICE_PAYLOAD_SUBMITTED:
            case VOICE_PAYLOAD_REJECTED: case VOICE_UPLOAD_TIMEOUT: case VOICE_FLOW_FAILED: voiceLast=event.name(); break;
            case REVOKE_SELF: case REVOKE_UNKNOWN: case REVOKE_BLOCKED: revokeLast=event.name(); revokeReason="not_observed"; break;
            case REVOKE_DB_MISSING: case REVOKE_ORIGINAL_MISSING: case REVOKE_QUERY_FAILED: case REVOKE_TARGET_ID_MISSING:
            case REVOKE_DIRECTION_UNVERIFIED: revokeReason=event.name(); break;
            default: break;
        }
    }
    synchronized Map<String,String> snapshot() {
        Map<String,String> out=new LinkedHashMap<>();
        for(Event e:Event.values()) out.put("event_"+e.name(),Integer.toString(counts[e.ordinal()]));
        out.put("voice_last",voiceLast);out.put("revoke_last",revokeLast);out.put("revoke_reason",revokeReason);
        return out;
    }
}
