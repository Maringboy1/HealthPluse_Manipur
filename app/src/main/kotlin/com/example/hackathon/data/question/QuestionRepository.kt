package com.example.hackathon.data.question

import android.content.Context
import org.json.JSONObject

data class AdaptiveQuestionOption(
  val id: String,
  val label: Map<String, String>,
  val icon: String
)

data class AdaptiveQuestion(
  val id: String,
  val problemId: String,
  val text: Map<String, String>,
  val audio: String,
  val icon: String,
  val answerType: String, // "yes_no", "single_choice", "stepper", "body_picture"
  val options: List<AdaptiveQuestionOption>,
  val redFlagCondition: String?
)

object QuestionRepository {
  private var cachedQuestions: Map<String, List<AdaptiveQuestion>>? = null
  const val VERSION = "1.0"

  fun getQuestionsForProblem(context: Context, problemId: String): List<AdaptiveQuestion> {
    if (cachedQuestions == null) {
      loadQuestions(context)
    }
    val list = cachedQuestions?.get(problemId)
    if (!list.isNullOrEmpty()) return list
    return cachedQuestions?.get("generic") ?: emptyList()
  }

  private fun loadQuestions(context: Context) {
    try {
      val jsonString = context.assets.open("questions/questions_v1.json").bufferedReader().use { it.readText() }
      val root = JSONObject(jsonString)
      val problemsObj = root.getJSONObject("problems")
      val map = mutableMapOf<String, List<AdaptiveQuestion>>()

      val keys = problemsObj.keys()
      while (keys.hasNext()) {
        val pId = keys.next()
        val pObj = problemsObj.getJSONObject(pId)
        val qArray = pObj.getJSONArray("questions")
        val qList = mutableListOf<AdaptiveQuestion>()

        for (i in 0 until qArray.length()) {
          val qObj = qArray.getJSONObject(i)
          val textObj = qObj.getJSONObject("text")
          val textMap = mutableMapOf<String, String>()
          val textKeys = textObj.keys()
          while (textKeys.hasNext()) {
            val k = textKeys.next()
            textMap[k] = textObj.getString(k)
          }

          val optionsList = mutableListOf<AdaptiveQuestionOption>()
          val optionsArray = qObj.optJSONArray("options")
          if (optionsArray != null) {
            for (j in 0 until optionsArray.length()) {
              val optObj = optionsArray.getJSONObject(j)
              val labelObj = optObj.getJSONObject("label")
              val labelMap = mutableMapOf<String, String>()
              val labelKeys = labelObj.keys()
              while (labelKeys.hasNext()) {
                val lk = labelKeys.next()
                labelMap[lk] = labelObj.getString(lk)
              }
              optionsList.add(
                AdaptiveQuestionOption(
                  id = optObj.getString("id"),
                  label = labelMap,
                  icon = optObj.optString("icon", "Check")
                )
              )
            }
          }

          qList.add(
            AdaptiveQuestion(
              id = qObj.getString("id"),
              problemId = pId,
              text = textMap,
              audio = qObj.optString("audio", "welcome_en"),
              icon = qObj.optString("icon", "Healing"),
              answerType = qObj.getString("answerType"),
              options = optionsList,
              redFlagCondition = if (qObj.isNull("redFlagCondition")) null else qObj.optString("redFlagCondition")
            )
          )
        }
        map[pId] = qList
      }
      cachedQuestions = map
    } catch (e: Exception) {
      cachedQuestions = emptyMap()
    }
  }
}

