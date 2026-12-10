package io.github.zilinhero.zilinvchat;
public final class ExportPathsSelfTest {
    public static void main(String[] args){
        if(!"Download/ZilinVchat/Voice/".equals(ExportPaths.VOICE) || !"Download/ZilinVchat/Chat/".equals(ExportPaths.CHAT) || !"Download/ZilinVchat/Logs/".equals(ExportPaths.LOGS))throw new AssertionError("destination mismatch");
        System.out.println("ExportPathsSelfTest OK");
    }
}
