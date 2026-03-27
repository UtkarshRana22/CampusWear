/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package com.example.myapplication.presentation


import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import okhttp3.*

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.JsonParser
import java.io.IOException
import androidx.navigation.NavController
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.CardDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Typography
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.gson.JsonObject


class MainActivity : ComponentActivity() {

    data class CookieResponse(

        @SerializedName("cookies")
        val cookies: String,

        @SerializedName("message")
        val message: String,

        @SerializedName("passResponse")
        val passResponse: Map<String, Any>,

        @SerializedName("postResponse")
        val postResponse: Map<String, Any>,

        @SerializedName("status")
        val status: String
    )





    private val jsonState = mutableStateOf<JsonObject?>(null)
    private val jsonState1 = mutableStateOf<JsonObject?>(null)
    val gson = Gson()

    private val tag = "HTTP_DEMO"

    private val client = OkHttpClient()

    fun login() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val requestBody = FormBody.Builder()
            .add("username", "")
            .add("password", "")
            .build()
        val cookie = prefs.getString("KEY", null)

        if (cookie != null) {
            // exists
            Log.d(tag, "Response sf code: ${cookie}")
            val text = "Already Logged IN!"
            val duration = Toast.LENGTH_SHORT

            val toast = Toast.makeText(this, text, duration) // in Activity
            toast.show()
        } else {
            // not saved yet
            val request =  Request.Builder()
                .url("https://campusapi.fly.dev/api/auth/login/")
                .post(requestBody)
                .build()

            client.newCall(request).enqueue(object : Callback {

                override fun onFailure(call: Call, e: IOException) {
                    Log.e("API", "Failed", e)
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseBody = response.body?.string()
                    var responsejsonbody=gson.fromJson(responseBody,CookieResponse::class.java)
                    Log.d("API", responseBody ?: "empty")
                    Log.d("API", responsejsonbody.cookies ?: "empty")
                  prefs.edit().putString("KEY", responsejsonbody.cookies).apply()
                }

            })
        }





    }




    fun getdo(navController: NavController) {

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val csrfToken=prefs.getString("KEY","KEY")?:"KEY"
        Log.d("xcsrftoken",csrfToken)
        val request = Request.Builder()
            .url("https://campusapi.fly.dev/api/auth/timetable/1")

            .addHeader("accept", "*/*")
            .addHeader("accept-language", "en-GB,en-US;q=0.9,en;q=0.8")
            .addHeader("content-type", "application/json")
            .addHeader("dnt", "1")
            .addHeader("origin", "https://campusweb.vercel.app")
            .addHeader("priority", "u=1, i")
            .addHeader("referer", "https://campusweb.vercel.app/")
            .addHeader(
                "sec-ch-ua",
                "\"Google Chrome\";v=\"143\", \"Chromium\";v=\"143\", \"Not A(Brand\";v=\"24\""
            )
            .addHeader("sec-ch-ua-mobile", "?0")
            .addHeader("sec-ch-ua-platform", "\"Windows\"")
            .addHeader("sec-fetch-dest", "empty")
            .addHeader("sec-fetch-mode", "cors")
            .addHeader("sec-fetch-site", "cross-site")
            .addHeader("x-csrf-token", csrfToken)
            .addHeader(
                "user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36"
            )

            .build()
        message("Requestig.....!")
        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                Log.e("API", "Request failed", e)
                message("Request Failed!")

            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                var ttresponse=response.body.toString()
                Log.d("ttcallabck",body?:"none")
                val root = JsonParser
                    .parseString(body)
                    .asJsonObject
                runOnUiThread {
                    jsonState.value = root
                    navController.navigate("timetable")
                }

                Log.d("ttcallabck-dayorder",root.get("day_order").toString())

            }
        })
    }

    fun clearval(){
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun message(text: String){

        val duration = Toast.LENGTH_SHORT

        val toast = Toast.makeText(this, text, duration)
        toast.show()
    }
    fun getattendance(navController: NavController){


        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val csrfToken=prefs.getString("KEY","KEY")?:"KEY"
        Log.d("xcsrftoken",csrfToken)
        val request = Request.Builder()
            .url("https://campusapi.fly.dev/api/auth/user/")

            .addHeader("accept", "*/*")
            .addHeader("accept-language", "en-GB,en-US;q=0.9,en;q=0.8")
            .addHeader("content-type", "application/json")
            .addHeader("dnt", "1")
            .addHeader("origin", "https://campusweb.vercel.app")
            .addHeader("priority", "u=1, i")
            .addHeader("referer", "https://campusweb.vercel.app/")
            .addHeader(
                "sec-ch-ua",
                "\"Google Chrome\";v=\"143\", \"Chromium\";v=\"143\", \"Not A(Brand\";v=\"24\""
            )
            .addHeader("sec-ch-ua-mobile", "?0")
            .addHeader("sec-ch-ua-platform", "\"Windows\"")
            .addHeader("sec-fetch-dest", "empty")
            .addHeader("sec-fetch-mode", "cors")
            .addHeader("sec-fetch-site", "cross-site")
            .addHeader("x-csrf-token", csrfToken)
            .addHeader(
                "user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36"
            )

            .build()
        message("Requestig.....!")
        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                Log.e("API", "Request failed", e)
                message("Request Failed!")

            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                var ttresponse=response.body.toString()
                Log.d("ttcallabck",body?:"none")
                val root = JsonParser
                    .parseString(body)
                    .asJsonObject
                runOnUiThread {
                    jsonState1.value = root
                    navController.navigate("attendance")
                }

                Log.d("ttcallabck-timetable","attendance")

            }
        })

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        super.onCreate(savedInstanceState)

        setTheme(R.style.Theme_DeviceDefault)

        setContent {
            NavContainer(
                onPowerClick = { login() },
                getdo = { navController -> getdo(navController) },
                get_att={navController -> getattendance(navController)},
                clearval = { clearval() },
                jsonState = jsonState,
                jsonState1 = jsonState1
            )
        }
    }
}


@Composable
fun NavContainer(
    onPowerClick: () -> Unit,
    getdo: (NavController) -> Unit,
    clearval: () -> Unit,
    get_att: (NavController) -> Unit,
    jsonState: MutableState<JsonObject?>,
    jsonState1: MutableState<JsonObject?>
) {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            PowerScreen(
                navController = navController,
                onPowerClick = onPowerClick,
                onDoCLick = { getdo(navController) },
                get_att={get_att(navController)},
                clearval = clearval
            )
        }

        composable("timetable") {
            jsonState.value?.let {
                TimetableList(it)
            }

        }
        composable("attendance") {
            jsonState1.value?.let {
                AttendanceScreen(it)
            }

        }
    }
}


@Composable
fun PowerScreen(
    navController: NavController,
    onPowerClick: () -> Unit,
    onDoCLick: () -> Unit,
    clearval: () -> Unit,
    get_att: () -> Unit,
) {
    Scaffold(
        timeText = { TimeText() }
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPowerClick,
                    modifier = Modifier.size(56.dp)
                ) {
                    Text("Login")
                }

                Button(
                    onClick = onDoCLick,
                    modifier = Modifier.size(56.dp)
                ) {
                    Text("📅⌚")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = get_att,
                    modifier = Modifier.size(56.dp)
                ) {
                    Text("%")
                }

                Button(
                    onClick = clearval,
                    modifier = Modifier.size(56.dp)
                ) {
                    Text("Logout")
                }
            }
        }
    }
}

@Composable
fun TimetableList(root: JsonObject) {

    val dayOrder = "Day"+root["day_order"].asString
    val timetable = root["timetable"].asJsonObject


    val today =
        timetable[dayOrder]?.asJsonObject
            ?: timetable["Day1"]?.asJsonObject
            ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()

    ) {


        today.entrySet().forEach { (time, value) ->
            val obj = value.asJsonObject
            val subject = obj["subject_name"].asString
            val type = obj["subject_type"].asString
            val room = obj["room_code"].asString

            if (subject != "No class") {

                item {
                    PeriodRow(
                        time = time,
                        subject = subject,
                        type = type,
                        room = room
                    )
                }
            }
        }
    }
}


@Composable
fun PeriodRow(
    time: String,
    subject: String,
    type: String,
    room: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)

    ) {
        Text(text = time, fontWeight = FontWeight.Bold)
        Text(text = subject)
        Text(
            text = "$type • $room",
            fontSize = 12.sp
        )
    }
}





@Composable
fun AttendanceScreen(json: JsonObject) {

    val coursesArray = json.getAsJsonArray("courses")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        items(coursesArray.size()) { index ->

            val obj = coursesArray[index].asJsonObject

            // skip non-attendance objects
            if (!obj.has("hoursConducted")) return@items

            val title = obj["courseTitle"].asString
            val category = obj["category"].asString
            val conducted = obj["hoursConducted"].asDouble
            val present = obj["hoursPresent"].asDouble
            val percent = obj["attendancePercent"].asDouble
            val margin = obj["margin"].asInt

            AttendanceCardRaw(
                title,
                category,

                percent,
                margin
            )
        }
    }
}











@Composable
fun AttendanceCardRaw(
    title: String,
    category: String,
    percent: Double,
    margin: Int
) {

    val progress = (percent / 100f).toFloat().coerceIn(0f, 1f)

    val color = when {
        margin == 0 -> Color.Red

        else -> Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = Color.Black
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(title, color = Color.White)

            Spacer(modifier = Modifier.height(6.dp))

            Text("Type: $category", color = Color.LightGray)

            Spacer(modifier = Modifier.height(8.dp))

            Box {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = color,
                    trackColor = color.copy(alpha = 0.2f)
                )

                Text(
                    text = "${percent}%",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Margin: $margin",
                color = color
            )
        }
    }
}