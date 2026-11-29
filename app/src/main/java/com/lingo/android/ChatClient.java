package com.lingo.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Base64;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import org.json.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jwt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

final class ChatClient {
 static final String RESOURCE="https://api.openai.com/v1", AUTH="https://auth.openai.com", SCOPE="chatgpt.tokens.use.direct";
 final SharedPreferences prefs; volatile JSONObject account; volatile ServerSocket listener;
 ChatClient(Context c){prefs=c.getSharedPreferences("auth",Context.MODE_PRIVATE);try{String saved=prefs.getString("session",null); if(saved!=null) account=new JSONObject(decrypt(saved));}catch(Exception ignored){prefs.edit().remove("session").apply();}}
 static byte[] bytes(String s){return s.getBytes(StandardCharsets.UTF_8);}
 static String b64(byte[] b){return Base64.encodeToString(b,Base64.URL_SAFE|Base64.NO_WRAP|Base64.NO_PADDING);}
 static String random(){byte[] b=new byte[32];new SecureRandom().nextBytes(b);return b64(b);}
 static String hash(String s)throws Exception{return b64(MessageDigest.getInstance("SHA-256").digest(bytes(s)));}
 static String form(String... pairs)throws Exception{StringJoiner j=new StringJoiner("&");for(int i=0;i<pairs.length;i+=2)j.add(URLEncoder.encode(pairs[i],"UTF-8")+"="+URLEncoder.encode(pairs[i+1],"UTF-8"));return j.toString();}
 private java.security.Key key()throws Exception{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(!ks.containsAlias("lingo_auth_v1")){KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder("lingo_auth_v1",KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());g.generateKey();}return ks.getKey("lingo_auth_v1",null);}
 private String encrypt(String s)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());return b64(c.getIV())+"."+b64(c.doFinal(bytes(s)));}
 private String decrypt(String s)throws Exception{String[] a=s.split("\\.",2);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.decode(a[0],Base64.URL_SAFE)));return new String(c.doFinal(Base64.decode(a[1],Base64.URL_SAFE)),StandardCharsets.UTF_8);}
 private void save(JSONObject value)throws Exception{String encrypted=encrypt(value.toString());if(!prefs.edit().putString("session",encrypted).commit())throw new IOException("تعذر حفظ الجلسة");account=value;}
 boolean connected(){return account!=null;} String label(){return account==null?"غير متصل":account.optString("email","ChatGPT");}
 synchronized void logout(){account=null;prefs.edit().remove("session").commit();}
 interface Browser {void open(String url);}
 void cancel(){try{if(listener!=null)listener.close();}catch(IOException ignored){}}
 synchronized void login(Browser browser)throws Exception{
  String host=prefs.getString("host",null);if(host==null){host="urn:uuid:"+UUID.randomUUID();prefs.edit().putString("host",host).commit();}
  String prior=account==null?"":account.getString("client_id"), sub=account==null?"":account.getString("subject");
  String state=random(),nonce=random(),verifier=random();
  try(ServerSocket server=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){listener=server;server.setSoTimeout(180000);String redirect="http://127.0.0.1:"+server.getLocalPort()+"/auth/callback";
   String q=form("client_id",prior.isEmpty()?"dynamic_agent_client":prior,"ext_agent_host_id",host,"response_type","code","redirect_uri",redirect,"scope","openid profile email offline_access resource.invoke "+SCOPE,"resource",RESOURCE,"state",state,"nonce",nonce,"code_challenge_method","S256","code_challenge",hash(verifier));if(prior.isEmpty())q+="&"+form("agent_name_hint","Lingo AI");
   browser.open(AUTH+"/api/accounts/authorize?"+q);long end=System.currentTimeMillis()+180000;
   while(System.currentTimeMillis()<end){try(Socket socket=server.accept()) {socket.setSoTimeout(5000);BufferedReader in=new BufferedReader(new InputStreamReader(socket.getInputStream(),StandardCharsets.UTF_8));String line=in.readLine();if(line==null||line.length()>16000)continue;String[] parts=line.split(" ");Uri uri=parts.length==3&&parts[0].equals("GET")?Uri.parse("http://127.0.0.1"+parts[1]):Uri.EMPTY;boolean valid="/auth/callback".equals(uri.getPath())&&state.equals(uri.getQueryParameter("state"));String h;int count=0;while((h=in.readLine())!=null&&!h.isEmpty()&&++count<60){} String msg=valid?"<!doctype html><html lang='ar' dir='rtl'><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Lingo AI</title><body style='background:#101820;color:#fff;font:18px sans-serif;text-align:center;padding:40px 20px'><h1 style='color:#76e5cb'>Lingo AI</h1><h2>تم استلام رمز التفويض</h2><p>ارجع إلى تطبيق Lingo AI لإكمال الاتصال والتحقق من الحساب.</p><p style='color:#a9b8c2'>استلام الرمز لا يعني اكتمال تسجيل الدخول.</p></body></html>":"Invalid callback.";byte[] body=bytes(msg);socket.getOutputStream().write(bytes("HTTP/1.1 "+(valid?"200 OK":"400 Bad Request")+"\r\nContent-Type: text/html; charset=utf-8\r\nCache-Control: no-store\r\nReferrer-Policy: no-referrer\r\nConnection: close\r\nContent-Length: "+body.length+"\r\n\r\n"));socket.getOutputStream().write(body);socket.getOutputStream().flush();if(!valid)continue;
   if(uri.getQueryParameter("error")!=null)throw new IOException("لم تكتمل الموافقة");String id=uri.getQueryParameter("client_id"),code=uri.getQueryParameter("code");if(id==null)id=prior;if(id.isEmpty()||id.equals("dynamic_agent_client")||!prior.isEmpty()&&!prior.equals(id)||code==null)throw new IOException("بيانات التسجيل غير صالحة");
   JSONObject t=token("grant_type","authorization_code","client_id",id,"code",code,"code_verifier",verifier,"redirect_uri",redirect,"resource",RESOURCE);
   JWTClaimsSet claims=verify(t.getString("id_token"),id,nonce);if(!sub.isEmpty()&&!sub.equals(claims.getSubject()))throw new IOException("الحساب مختلف؛ افصل الحساب السابق أولًا");if(!hasScope(t.optString("scope"))||t.optString("access_token").isEmpty())throw new IOException("لم يُمنح إذن استخدام الاشتراك");t.put("client_id",id).put("subject",claims.getSubject()).put("email",claims.getStringClaim("email")).put("expires",System.currentTimeMillis()+t.optLong("expires_in",3600)*1000);save(t);return;}}
   throw new IOException("انتهت مهلة تسجيل الدخول");
  }finally{listener=null;}
 }
 static boolean hasScope(String s){return Arrays.asList(s.split("\\s+")).contains(SCOPE);}
 JWTClaimsSet verify(String token,String id,String nonce)throws Exception{SignedJWT jwt=SignedJWT.parse(token);JWKSet keys;try{keys=JWKSet.parse(request(AUTH+"/.well-known/jwks.json",null,null,null));}catch(UnknownHostException e){throw new IOException("تعذر DNS أثناء التحقق من الهوية. تحقق من اتصال التطبيق وأعد تسجيل الدخول.",e);}JWK jwk=keys.getKeyByKeyId(jwt.getHeader().getKeyID());JWSVerifier verifier;
  if(jwk instanceof RSAKey && JWSAlgorithm.RS256.equals(jwt.getHeader().getAlgorithm()))verifier=new RSASSAVerifier((RSAKey)jwk);else if(jwk instanceof ECKey && JWSAlgorithm.ES256.equals(jwt.getHeader().getAlgorithm()))verifier=new ECDSAVerifier((ECKey)jwk);else throw new SecurityException("خوارزمية التحقق غير مدعومة");
  if(!jwt.verify(verifier))throw new SecurityException("توقيع الهوية غير صالح");JWTClaimsSet c=jwt.getJWTClaimsSet();Date exp=c.getExpirationTime(),iat=c.getIssueTime();long now=System.currentTimeMillis();if(!AUTH.equals(c.getIssuer())||!c.getAudience().contains(id)||(c.getAudience().size()>1&&!id.equals(c.getStringClaim("azp")))||exp==null||exp.getTime()<now||iat==null||iat.getTime()>now+5000||!nonce.equals(c.getStringClaim("nonce"))||c.getSubject()==null)throw new SecurityException("هوية الحساب غير صالحة");return c;}
 JSONObject token(String... fields)throws Exception{try{return new JSONObject(request(AUTH+"/api/accounts/oauth/token",form(fields),"application/x-www-form-urlencoded",null));}catch(UnknownHostException e){throw new IOException("تعذر DNS أثناء الاتصال بخادم التفويض. تحقق من DNS أو قيود VPN لهذا التطبيق ثم أعد تسجيل الدخول.",e);}}
 synchronized String access()throws Exception{if(account==null)throw new IOException("سجّل الدخول أولًا");if(account.optLong("expires")>System.currentTimeMillis()+60000)return account.getString("access_token");JSONObject t=token("grant_type","refresh_token","client_id",account.getString("client_id"),"refresh_token",account.getString("refresh_token"),"resource",RESOURCE);if(t.optString("access_token").isEmpty()||t.has("scope")&&!hasScope(t.getString("scope")))throw new IOException("انتهى إذن الحساب");JSONObject next=new JSONObject(account.toString());for(Iterator<String> i=t.keys();i.hasNext();){String k=i.next();next.put(k,t.get(k));}next.put("expires",System.currentTimeMillis()+t.optLong("expires_in",3600)*1000);save(next);return next.getString("access_token");}
 // Retry DNS failures only before a request body is attempted. Never replay a submitted translation or OAuth code.
 static String request(String url,String data,String type,String bearer)throws Exception{
  long[] delays={0,2000,5000,10000};
  for(int attempt=0;attempt<delays.length;attempt++){
   if(delays[attempt]>0)Thread.sleep(delays[attempt]);
   HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();boolean bodyStarted=false;
   c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(60000);
   if(bearer!=null)c.setRequestProperty("Authorization","Bearer "+bearer);
   try{
    if(data!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type",type);byte[] payload=bytes(data);c.setFixedLengthStreamingMode(payload.length);c.connect();bodyStarted=true;try(OutputStream o=c.getOutputStream()){o.write(payload);}}
    int status=c.getResponseCode();if(status<200||status>=300)throw new IOException(status==429?"بلغت حد الاستخدام (429)":"تعذر الاتصال (HTTP "+status+")");
    try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>4000000)throw new IOException("الاستجابة كبيرة جدًا");}return out.toString("UTF-8");}
   }catch(UnknownHostException e){if(bodyStarted||attempt==delays.length-1)throw e;}
   finally{c.disconnect();}
  }
  throw new IOException("تعذر حل اسم خادم الاتصال");
 }
 JSONArray models()throws Exception{JSONObject r=new JSONObject(request(RESOURCE+"/models",null,null,access()));JSONArray a=r.optJSONArray("models");if(a==null)a=r.optJSONArray("data");JSONArray out=new JSONArray();if(a!=null)for(int i=0;i<a.length();i++){JSONObject m=a.optJSONObject(i);if(m==null||m.has("visibility")&&!"list".equals(m.optString("visibility")))continue;String id=m.optString("slug",m.optString("id"));if(!id.isEmpty())out.put(new JSONObject().put("id",id).put("name",m.optString("display_name",id)));}return out;}
 JSONArray translate(String model,JSONArray batch,TranslationProfile profile)throws Exception{JSONObject body=new JSONObject().put("model",model).put("store",false).put("stream",true).put("instructions",profile.instructions()).put("input",new JSONArray().put(new JSONObject().put("role","user").put("content",batch.toString())));
  String s=request(RESOURCE+"/responses",body.toString(),"application/json",access());StringBuilder output=new StringBuilder();boolean completed=false;for(String line:s.split("\n")){if(!line.startsWith("data:"))continue;String payload=line.substring(5).trim();if(payload.isEmpty()||payload.equals("[DONE]"))continue;JSONObject e=new JSONObject(payload);String type=e.optString("type");if(type.equals("response.output_text.delta"))output.append(e.optString("delta"));if(type.equals("response.completed"))completed=true;if(Arrays.asList("response.failed","response.incomplete","error").contains(type))throw new IOException("لم تكتمل الترجمة");}if(!completed)throw new IOException("انقطع الاتصال قبل اكتمال الترجمة");JSONArray rows=new JSONArray(output.toString().trim().replaceAll("^```(?:json)?\\s*|\\s*```$",""));Set<Integer> expected=new HashSet<>();for(int i=0;i<batch.length();i++)expected.add(batch.getJSONObject(i).getInt("id"));if(rows.length()!=expected.size())throw new IOException("عدد المقاطع غير مطابق");for(int i=0;i<rows.length();i++){JSONObject row=rows.getJSONObject(i);Object id=row.get("id");if(!(id instanceof Integer)||!expected.remove((Integer)id)||row.getString("text").trim().isEmpty()||row.getString("text").length()>6000)throw new IOException("صيغة الترجمة غير مطابقة");}return rows;
 }
}
