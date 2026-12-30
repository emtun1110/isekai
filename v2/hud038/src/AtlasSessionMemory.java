package vn.isekai;
import java.lang.ref.WeakReference;

/** No persistence to disk, and never transfer a view between connection identities. */
final class AtlasSessionMemory<T>{
 private WeakReference<Object> owner=new WeakReference<>(null);
 private T view;
 void put(Object connection,T next){
  if(connection==null){clear();return;}
  owner=new WeakReference<>(connection);view=next;
 }
 T get(Object connection){
  if(connection==null||owner.get()!=connection){clear();return null;}
  return view;
 }
 void clear(){owner.clear();view=null;}
}
