package com.orvix.backup
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
object Api {
    const val BASE_URL = "https://easy-server.ahamedsujon495.workers.dev"
    var token: String? = null
    fun post(path:String, data:JSONObject):JSONObject = request(path,"POST",data)
    fun get(path:String):JSONObject = request(path,"GET",null)
    private fun request(path:String,method:String,data:JSONObject?):JSONObject {
        val c=URL(BASE_URL+path).openConnection() as HttpURLConnection
        c.requestMethod=method; c.connectTimeout=20000; c.readTimeout=30000
        c.setRequestProperty("Content-Type","application/json")
        token?.let{c.setRequestProperty("Authorization","Bearer $it")}
        if(data!=null){c.doOutput=true;c.outputStream.use{it.write(data.toString().toByteArray())}}
        val stream=if(c.responseCode<400)c.inputStream else c.errorStream
        val result=stream.bufferedReader().use{it.readText()}
        if(c.responseCode>=400) throw IllegalStateException(result)
        return JSONObject(result)
    }
}
