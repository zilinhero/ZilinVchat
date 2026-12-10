package io.github.zilinhero.zilinvchat;

import android.content.Context;
import android.util.Log;
import java.lang.reflect.Method;

/** CN/OEM experiment: inspect loader identity after the existing hook is installed.
 * No new hooks, no class initialization requested, no path or user-data logging.
 */
final class AntiRevokeLoaderProbe {
    private static final String TAG="ZilinVchat";
    private static final String[] TYPES={"com.tencent.mm.storage.g9",
        "com.tencent.mm.storage.f9", "com.tencent.mm.plugin.messenger.foundation.h2",
        "com.tencent.wcdb.database.SQLiteDatabase"};
    private AntiRevokeLoaderProbe() {}

    static void inspect(Context context,ClassLoader bound,Method installed) {
        try {
            String base=context.getApplicationInfo().sourceDir;
            ClassLoader[] loaders={bound,context.getClassLoader(),context.getClass().getClassLoader(),
                context.getApplicationContext()==null?null:context.getApplicationContext().getClassLoader(),
                Thread.currentThread().getContextClassLoader()};
            String[] roles={"bound_loader","activity_context","activity_defining","application_context","worker_context"};
            Class<?>[] originals=new Class<?>[TYPES.length];
            for(int i=0;i<TYPES.length;i++) originals[i]=lookup(TYPES[i],bound);
            for(int i=0;i<loaders.length;i++) {
                ClassLoader candidate=loaders[i];
                Log.i(TAG,"REVOKE_LOADER role="+roles[i]+" sameBound="+(candidate==bound)+" "+describe(candidate,base));
                if(candidate==null) continue;
                Class<?> actual=lookup(installed.getDeclaringClass().getName(),candidate);
                boolean signature=false;
                if(actual!=null) try {
                    // Resolve parameter types in the candidate loader, not the old one.
                    Class<?>[] types=installed.getParameterTypes().clone();
                    for(int j=0;j<types.length;j++) if(!types[j].isPrimitive())
                        types[j]=Class.forName(types[j].getName(),false,candidate);
                    Method m=actual.getDeclaredMethod(installed.getName(),types);
                    signature=m.getReturnType()==void.class && !java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        && !java.lang.reflect.Modifier.isAbstract(m.getModifiers()) && !java.lang.reflect.Modifier.isNative(m.getModifiers());
                } catch(Throwable ignored) {}
                Log.i(TAG,"REVOKE_LOADER_CLASS role="+roles[i]+" target=revoke result="+relation(installed.getDeclaringClass(),actual)
                    +" signature="+signature+" "+describe(actual==null?null:actual.getClassLoader(),base));
                for(int j=0;j<TYPES.length;j++) {
                    Class<?> cls=lookup(TYPES[j],candidate);
                    Log.i(TAG,"REVOKE_LOADER_CLASS role="+roles[i]+" target="+TYPES[j]+" result="+relation(originals[j],cls)
                        +" "+describe(cls==null?null:cls.getClassLoader(),base));
                }
            }
            Log.i(TAG,"REVOKE_LOADER_PROBE status=complete behavior=unchanged");
        } catch(Throwable e) {
            Log.w(TAG,"REVOKE_LOADER_PROBE status=failed kind="+e.getClass().getSimpleName());
        }
    }
    private static Class<?> lookup(String name,ClassLoader loader) {
        if(loader==null)return null;
        try {return Class.forName(name,false,loader);} catch(Throwable e) {return null;}
    }
    private static String relation(Class<?> original,Class<?> candidate) {
        if(candidate==null)return "unresolved";
        if(original==null)return "baseline_unresolved";
        return original==candidate?"same_class":"different_class";
    }
    private static String describe(ClassLoader loader,String base) {
        if(loader==null)return "loader=none";
        String description="";
        try {description=String.valueOf(loader);} catch(Throwable ignored) {}
        return "loader="+loader.getClass().getName()+" id="+Integer.toHexString(System.identityHashCode(loader))
            +" baseMarker="+(base!=null&&!base.isEmpty()&&description.contains(base))
            +" patchMarker="+(description.contains("/tinker/")||description.contains("tinker_classN"));
    }
}
