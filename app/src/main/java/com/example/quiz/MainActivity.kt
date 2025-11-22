package com.example.quiz

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerTopic: Spinner
    private lateinit var btnStart: Button
    private lateinit var btnSubmit: Button
    private lateinit var tvQuestion: TextView
    private lateinit var tvScore: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvAuthor: TextView
    private lateinit var rgOptions: RadioGroup
    private lateinit var rbOption1: RadioButton
    private lateinit var rbOption2: RadioButton
    private lateinit var rbOption3: RadioButton
    private lateinit var rbOption4: RadioButton

    private var allQuestions: Map<String, List<Question>> = emptyMap()
    private var currentQuestionIndex = 0
    private var currentTopicQuestions: List<Question> = emptyList()
    private var score = 5

    private var timer: CountDownTimer? = null
    private val timeLimit: Long = 60_000 // ۶۰ ثانیه

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        initQuestions()
        initSpinner()

        btnStart.setOnClickListener { startQuiz() }
        btnSubmit.setOnClickListener { submitAnswer() }
    }

    private fun initViews() {
        spinnerTopic = findViewById(R.id.spinnerTopic)
        btnStart = findViewById(R.id.btnStart)
        btnSubmit = findViewById(R.id.btnSubmit)
        tvQuestion = findViewById(R.id.tvQuestion)
        tvScore = findViewById(R.id.tvScore)
        tvTimer = findViewById(R.id.tvTimer)
        tvStatus = findViewById(R.id.tvStatus)
        tvAuthor = findViewById(R.id.tvAuthor)
        rgOptions = findViewById(R.id.rgOptions)
        rbOption1 = findViewById(R.id.rbOption1)
        rbOption2 = findViewById(R.id.rbOption2)
        rbOption3 = findViewById(R.id.rbOption3)
        rbOption4 = findViewById(R.id.rbOption4)

        // ناحیه سؤال در شروع مخفی است، ولی نام «امیرحسین ملوکی» همیشه نمایش داده می‌شود
        setQuestionAreaVisible(false)
    }

    private fun initSpinner() {
        val topics = listOf("سیاسی", "اقتصادی", "محیط‌زیست", "تکنولوژی")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, topics)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTopic.adapter = adapter
    }

    private fun initQuestions() {
        // 🟥 سوال‌های سخت‌تر سیاسی
        val political = listOf(
            Question(
                "اصل تفکیک قوا در علوم سیاسی بیشتر با کدام هدف طراحی شده است؟",
                listOf(
                    "جلوگیری از تمرکز قدرت و سوءاستفاده",
                    "افزایش سرعت تصمیم‌گیری",
                    "کاهش هزینه‌های اداری",
                    "افزایش درآمد دولت"
                ),
                0
            ),
            Question(
                "در ساختار سیاسی ایران، کدام نهاد وظیفه تفسیر قانون اساسی را بر عهده دارد؟",
                listOf(
                    "شورای نگهبان",
                    "مجلس شورای اسلامی",
                    "قوه قضائیه",
                    "مجمع تشخیص مصلحت نظام"
                ),
                0
            ),
            Question(
                "انتخابات رقابتی سالم معمولاً کدام ویژگی را باید داشته باشد؟",
                listOf(
                    "دسترسی برابر نامزدها به رسانه‌ و اطلاع‌رسانی",
                    "حذف کامل احزاب سیاسی",
                    "عدم حضور ناظران مستقل",
                    "محرمانه نبودن رأی‌دهی"
                ),
                0
            ),
            Question(
                "کدام گزینه بهتر مفهوم «حاکمیت قانون» را توضیح می‌دهد؟",
                listOf(
                    "برتری قانون نسبت به اراده افراد و مقامات",
                    "تبعیت قانون از منافع قدرتمندان",
                    "بی‌ثباتی پیوسته قوانین",
                    "اجرای سلیقه‌ای قوانین توسط افراد"
                ),
                0
            )
        )

        // 🟦 سوال‌های سخت‌تر اقتصادی
        val economic = listOf(
            Question(
                "رشد اقتصادی واقعی معمولاً چگونه به‌صورت ساده محاسبه می‌شود؟",
                listOf(
                    "رشد تولید ناخالص داخلی اسمی منهای نرخ تورم",
                    "صرفاً افزایش حجم نقدینگی",
                    "افزایش واردات یک کشور",
                    "افزایش تعداد شاغلان بدون توجه به بهره‌وری"
                ),
                0
            ),
            Question(
                "کدام مورد نمونه‌ای از سیاست پولی انقباضی است؟",
                listOf(
                    "افزایش نرخ بهره بانکی توسط بانک مرکزی",
                    "کاهش نرخ بهره بانکی",
                    "افزایش مخارج دولت",
                    "کاهش مالیات‌ها"
                ),
                0
            ),
            Question(
                "پایین بودن بیش از حد نرخ بهره حقیقی (واقعی) می‌تواند معمولاً چه اثری داشته باشد؟",
                listOf(
                    "تشویق سفته‌بازی و هجوم به بازار دارایی‌ها",
                    "افزایش شدید پس‌انداز بلندمدت",
                    "کاهش کامل تورم",
                    "افزایش ارزش پول ملی در همه بازارها"
                ),
                0
            ),
            Question(
                "کدام گزینه تعریف نزدیک‌تری به «بیکاری ساختاری» دارد؟",
                listOf(
                    "عدم تطابق مهارت‌های نیروی کار با نیازهای بازار کار",
                    "بیکاری به‌دلیل تعطیلی موقت کارخانه",
                    "بیکاری به‌دلیل رکود کوتاه‌مدت فصلی",
                    "بیکاری در اثر اعتصاب کارگران"
                ),
                0
            )
        )

        // 🟩 سوال‌های سخت‌تر محیط‌زیست
        val environment = listOf(
            Question(
                "اثر گلخانه‌ای عمدتاً به چه دلیلی تشدید می‌شود؟",
                listOf(
                    "افزایش غلظت گازهایی مانند CO2 و متان در جو",
                    "کاهش فشار هوا در سطح دریا",
                    "افزایش میزان اکسیژن در جو",
                    "کاهش فعالیت آتشفشان‌ها"
                ),
                0
            ),
            Question(
                "کدام گزینه نمونه‌ای از «توسعه پایدار» است؟",
                listOf(
                    "استفاده از منابع به شکلی که نیاز نسل‌های آینده را به خطر نیندازد",
                    "استخراج حداکثری منابع در کوتاه‌مدت",
                    "کاهش شدید هزینه‌ها با نادیده گرفتن آلودگی",
                    "تمرکز صرف بر رشد اقتصادی بدون توجه به محیط‌زیست"
                ),
                0
            ),
            Question(
                "کدام فعالیت بیشترین سهم را در انتشار دی‌اکسید کربنِ ناشی از انسان دارد؟",
                listOf(
                    "سوزاندن سوخت‌های فسیلی برای تولید انرژی",
                    "فعالیت‌های گردشگری",
                    "تبخیر طبیعی از اقیانوس‌ها",
                    "تنفس انسان‌ها"
                ),
                0
            ),
            Question(
                "جنگل‌زدایی گسترده در بلندمدت چه پیامدی می‌تواند داشته باشد؟",
                listOf(
                    "کاهش ظرفیت جذب CO2 و تشدید تغییرات اقلیمی",
                    "افزایش طبیعی بارندگی در همان منطقه",
                    "کاهش دمای میانگین زمین",
                    "افزایش تنوع زیستی در همان منطقه"
                ),
                0
            )
        )

        // 🟨 سوال‌های سخت‌تر تکنولوژی
        val technology = listOf(
            Question(
                "کدام گزینه بهترین تعریف برای «یادگیری ماشین» (Machine Learning) است؟",
                listOf(
                    "ایجاد الگوریتم‌هایی که از داده‌ها الگو یاد می‌گیرند و بدون برنامه‌نویسی صریح بهبود می‌یابند",
                    "نوشتن برنامه به زبان اسمبلی",
                    "افزایش سرعت سخت‌افزار بدون تغییر نرم‌افزار",
                    "هر نوع برنامه‌نویسی روی گوشی موبایل"
                ),
                0
            ),
            Question(
                "در معماری میکروسرویس‌ها (Microservices)، معمولاً کدام مزیت برجسته است؟",
                listOf(
                    "قابلیت مقیاس‌پذیری مستقل هر سرویس",
                    "یکپارچه بودن کامل کد در یک سرویس واحد",
                    "عدم نیاز به استقرار جداگانه سرویس‌ها",
                    "وابستگی شدید همه بخش‌ها به یک پایگاه‌داده واحد"
                ),
                0
            ),
            Question(
                "در امنیت اطلاعات، «احراز هویت دومرحله‌ای» (2FA) عمدتاً برای چه هدفی استفاده می‌شود؟",
                listOf(
                    "کاهش ریسک دسترسی غیرمجاز با افزودن یک لایه اعتبارسنجی اضافه",
                    "افزایش سرعت ورود کاربر به سیستم",
                    "جلوگیری از خراب شدن سخت‌افزار",
                    "جایگزینی کامل رمز عبور"
                ),
                0
            ),
            Question(
                "در شبکه‌های رایانه‌ای، استفاده از پروتکل HTTPS به‌جای HTTP چه مزیتی دارد؟",
                listOf(
                    "رمزنگاری ارتباط بین کاربر و سرور و افزایش امنیت تبادل داده",
                    "افزایش سرعت نمایش همه سایت‌ها به‌طور مطلق",
                    "حذف نیاز به گواهی دیجیتال",
                    "قطع ارتباط با تمام سرورهای خارجی"
                ),
                0
            )
        )

        allQuestions = mapOf(
            "سیاسی" to political,
            "اقتصادی" to economic,
            "محیط‌زیست" to environment,
            "تکنولوژی" to technology
        )
    }

    private fun startQuiz() {
        val topic = spinnerTopic.selectedItem.toString()
        currentTopicQuestions = allQuestions[topic] ?: emptyList()
        if (currentTopicQuestions.isEmpty()) return

        currentQuestionIndex = 0
        score = 5
        tvScore.text = "امتیاز: $score"
        tvStatus.text = ""

        setQuestionAreaVisible(true)
        loadQuestion()
    }

    private fun loadQuestion() {
        if (currentQuestionIndex >= currentTopicQuestions.size) {
            showFinalScore()
            return
        }

        val q = currentTopicQuestions[currentQuestionIndex]
        tvQuestion.text = q.text
        rbOption1.text = q.options[0]
        rbOption2.text = q.options[1]
        rbOption3.text = q.options[2]
        rbOption4.text = q.options[3]

        rgOptions.clearCheck()
        tvStatus.text = ""

        startTimer()
    }

    private fun startTimer() {
        timer?.cancel()

        timer = object : CountDownTimer(timeLimit, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvTimer.text = "زمان: ${millisUntilFinished / 1000}"
            }

            override fun onFinish() {
                if (currentQuestionIndex >= currentTopicQuestions.size) {
                    showFinalScore()
                    return
                }

                score--
                tvScore.text = "امتیاز: $score"
                tvStatus.text = "⛔ زمان تمام شد!"
                nextQuestion()
            }
        }.start()
    }

    private fun submitAnswer() {
        if (currentQuestionIndex >= currentTopicQuestions.size) return

        val checkedId = rgOptions.checkedRadioButtonId

        if (checkedId == -1) {
            Toast.makeText(this, "یک گزینه را انتخاب کنید", Toast.LENGTH_SHORT).show()
            return
        }

        timer?.cancel()

        val selectedIndex = when (checkedId) {
            R.id.rbOption1 -> 0
            R.id.rbOption2 -> 1
            R.id.rbOption3 -> 2
            else -> 3
        }

        val correctIndex = currentTopicQuestions[currentQuestionIndex].correctIndex

        if (selectedIndex == correctIndex) {
            tvStatus.text = "✔ پاسخ درست بود"
        } else {
            tvStatus.text = "❌ پاسخ اشتباه"
            score--
            tvScore.text = "امتیاز: $score"
        }

        nextQuestion()
    }

    private fun nextQuestion() {
        currentQuestionIndex++

        if (currentQuestionIndex >= currentTopicQuestions.size) {
            showFinalScore()
        } else {
            tvQuestion.postDelayed({
                loadQuestion()
            }, 800)
        }
    }

    private fun showFinalScore() {
        timer?.cancel()

        tvQuestion.text = "پایان آزمون"
        tvStatus.text = "امتیاز نهایی شما: $score از 5"

        rgOptions.visibility = View.GONE
        btnSubmit.visibility = View.GONE
        tvTimer.visibility = View.GONE
    }

    private fun setQuestionAreaVisible(visible: Boolean) {
        val v = if (visible) View.VISIBLE else View.GONE

        tvQuestion.visibility = v
        tvTimer.visibility = v
        tvScore.visibility = v
        rgOptions.visibility = v
        btnSubmit.visibility = v
        tvStatus.visibility = v
    }
}
