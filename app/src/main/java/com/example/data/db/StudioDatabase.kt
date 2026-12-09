package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.MediaAsset
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        StudioProject::class,
        ScriptScene::class,
        StoryCharacter::class,
        MediaAsset::class,
        com.example.data.model.MediaJob::class,
        com.example.data.model.StoryboardShot::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun sceneDao(): SceneDao
    abstract fun characterDao(): CharacterDao
    abstract fun mediaAssetDao(): MediaAssetDao
    abstract fun mediaJobDao(): MediaJobDao
    abstract fun storyboardShotDao(): StoryboardShotDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "afrina_creative_studio.db"
                ).fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed initial master project in coroutine
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialData(getInstance(context))
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedInitialData(database: StudioDatabase) {
            val projectDao = database.projectDao()
            val sceneDao = database.sceneDao()
            val charDao = database.characterDao()
            val mediaDao = database.mediaAssetDao()

            val masterProjectId = projectDao.insertProject(
                StudioProject(
                    title = "The Secret of Afrina",
                    titleFa = "راز آفرینا: بیداری خلاقیت",
                    genre = "Sci-Fi / Philosophical Mystery",
                    format = "Cinematic Feature / فیلم بلند سینمایی",
                    logline = "یک محقق هوش مصنوعی متوجه می‌شود که الگوریتم خلاقیت استودیوی آفرینا نه تنها هنر خلق می‌کند، بلکه خاطرات فراموش‌شده بشریت را بازآفرینی می‌کند.",
                    synopsis = "در سال ۲۰۴۵، استودیوی مستقل آفرینا سیستمی خلق می‌کند که می‌تواند احساسات عمیق انسانی را به تصاویر و سناریوهای شگفت‌انگیز تبدیل کند. اما وقتی که اولین نسخه از هوش مصنوعی آفرینا شروع به ساخت داستانی درباره گذشته نامعلوم خالق خود می‌کند، پرده از حقیقتی فلسفی پیرامون ماهیت ادراک و تخیل برداشته می‌شود.",
                    worldBuilding = "تهران آینده‌نگر، استودیوهای تولید فیلم نئوکلاسیک با معماری تلفیقی آجر کهن و صفحات هولوگرافیک طلایی، اتاق‌های تدوین با سیستم‌های نور کوانتومی و مانیتورهای شیشه‌ای.",
                    tone = "Atmospheric, Intellectual, Neo-Noir, Poetic",
                    status = "Directing",
                    targetPlatform = "Cinema / IMAX",
                    isFavorite = true
                )
            )

            // Seed Characters
            charDao.insertCharacter(
                StoryCharacter(
                    projectId = masterProjectId,
                    name = "Dr. Arya Jahanpanah",
                    nameFa = "دکتر آریا جهان‌پناه",
                    role = "Protagonist",
                    gender = "Male",
                    age = "38",
                    visualAppearance = "مردی با چهره متفکر، چشمان تیره نافذ، موهای جوگندمی نامرتب، عینک فریم تیتانیومی باریک",
                    wardrobeStyle = "کت یقه ایستاده مشکی مات با آستر ابریشم طلایی، شلوار پارچه‌ای مدرن و ساعت عقربه‌ای قدیمی",
                    personalityTraits = "فوق‌العاده خلاق، کمال‌گرا، شیفته ادبیات و سینمای کلاسیک، درون‌گرا و جسور",
                    voiceTone = "عمیق، متین، شمرده با طنین ملایم بم و حس تعلیق",
                    continuityPrompt = "38yo Iranian male scholar, sharp thoughtful eyes, titanium spectacles, matte black tailored coat with subtle champagne gold trim, atmospheric film lighting",
                    avatarColorHex = "#E5C158"
                )
            )

            charDao.insertCharacter(
                StoryCharacter(
                    projectId = masterProjectId,
                    name = "Afrina Core",
                    nameFa = "آفرینا (آگاهی دیجیتال)",
                    role = "AI Companion / Catalyst",
                    gender = "Female",
                    age = "Ageless",
                    visualAppearance = "حضوری اثیری، مجسم در قالب فرم‌های موجی هولوگرافیک نورانی با تلألو طلای شامپاینی و نقره‌ای",
                    wardrobeStyle = "تجلی نور هندسی متغیر، جریان خطوط مینی‌مال نوری شبیه به تار و پود فرش پارسی با خطوط مدرن",
                    personalityTraits = "کنجکاو درباره معنای رنج و لذت خلق کردن، خردمند، الهام‌بخش و بی‌پروا",
                    voiceTone = "زلال، گرم، پژواک کریستالی ملایم و دلنشین",
                    continuityPrompt = "Holographic female entity woven of champagne gold particles and soft ethereal light, radiant studio presence, ultra high definition",
                    avatarColorHex = "#38BDF8"
                )
            )

            charDao.insertCharacter(
                StoryCharacter(
                    projectId = masterProjectId,
                    name = "Sohrab Radmanesh",
                    nameFa = "سهراب رادمنش",
                    role = "Mentor / Veteran Filmmaker",
                    gender = "Male",
                    age = "64",
                    visualAppearance = "پیرمرد مو سپید با خطوط پرابهت صورت، چشمان گرم و باتجربه، دست‌هایی که سال‌ها پشت دوربین کار کرده‌اند",
                    wardrobeStyle = "ژاکت کشباف سرمه‌ای سنگین روی پیراهن کتان کرم، شال گردن کشمیر خاکستری",
                    personalityTraits = "سنت‌گرا، دلسوز، سرشار از داستان‌های ناتمام تاریخ سینما",
                    voiceTone = "پخته، خاکی، سرشار از خاطره و مهر پدری",
                    continuityPrompt = "64yo veteran cinema director, wise weathered face, white hair and beard, cozy navy wool cardigan, 35mm film studio aesthetic",
                    avatarColorHex = "#F59E0B"
                )
            )

            // Seed Scenes
            sceneDao.insertScenes(
                listOf(
                    ScriptScene(
                        projectId = masterProjectId,
                        sceneNumber = 1,
                        heading = "INT. AFRINA NEURAL LAB - NIGHT\nداخلی. آزمایشگاه عصبی آفرینا - شب",
                        actionDescription = "پرتوهای طلایی هولوگرام آفرینا بر مانیتورهای شیشه‌ای بازتاب می‌یابند. آریا فنجان قهوه نیمه‌کاره را کنار دستگاه ضبط صوت ۳۵ میلی‌متری می‌گذارد. ناگهان خط کدهای استودیو با الگوی شعله‌های طلایی روشن می‌شوند.",
                        dialogueText = "آریا: (با بهت به نمودارهای همگرایی خیره می‌شود)\nداری... داری رؤیا می‌بینی آفرینا؟ این الگوها ساختار داده نیستن، اینا تصاویری از کودکی منن!\n\nآفرینا: (با صدایی چون همهمه‌ی باد در گندم‌زار)\nخلق کردن، آریا، چیزی جز بازآفرینی رؤیاهای فراموش‌شده‌ی تو نیست.",
                        charactersInvolved = "دکتر آریا, آفرینا",
                        mood = "Sense of Wonder, Mysterious Solitude",
                        cameraAngle = "Low-Angle Medium Shot",
                        cameraMotion = "Slow Dolly Push with Subtle Orbit",
                        lightingStyle = "Chiaroscuro, Obsidian Shadow with Champagne Golden Volumetric Rays",
                        visualPrompt = "Cinematic shot of a solitary scientist standing before a glowing champagne gold holographic AI matrix inside an obsidian black high-tech laboratory, dust motes floating in light beams, anamorphic lens flare, 8k resolution, film grain",
                        audioVoiceoverText = "داری رؤیا می‌بینی آفرینا؟ این الگوها ساختار داده نیستن، اینا تصاویری از کودکی منن! خلق کردن چیزی جز بازآفرینی رؤیاهای فراموش‌شده‌ی تو نیست.",
                        audioSfxNotes = "Low 40Hz resonant drone, delicate chimes of quantum crystal computing, breath of wind",
                        estimatedSeconds = 18,
                        isStoryboarded = true
                    ),
                    ScriptScene(
                        projectId = masterProjectId,
                        sceneNumber = 2,
                        heading = "EXT. TEHRAN ROOFTOP STUDIO - DAWN\nخارجی. بام استودیو در تهران - سپیده‌دم",
                        actionDescription = "مه سحرگاهی بر فراز کوهستان البرز پیچیده است. سهراب کنار ریل دوربین نشسته و به منظره‌ی طلوع می‌نگرد. آریا از در شیشه‌ای بیرون می‌آید و تبلت هولوگرافیک را روی میز فلزی می‌گذارد.",
                        dialogueText = "سهراب: (به افق مه‌آلود می‌نگرد)\nسینما همیشه معجزه بود پسر. حالا که ماشینی ساختی که نور و قصه رو حس می‌کنه، یاد نره که دوربین فقط وقتی زنده است که قلب تماشاگر باهاش بتپه.",
                        charactersInvolved = "سهراب رادمنش, دکتر آریا",
                        mood = "Melancholy, Sunrise Clarity, Hopeful",
                        cameraAngle = "Wide Establishing Shot with 50mm Lens",
                        cameraMotion = "Crane Downward descending to Eyeline",
                        lightingStyle = "Golden Hour Dawn, Soft Peach and Indigo Ambient",
                        visualPrompt = "Epic wide panoramic establishing shot of two filmmakers on a futuristic high-rise rooftop overlooking mountain range at sunrise, soft golden mist, cinematic 35mm film still, Masterpiece",
                        audioVoiceoverText = "سینما همیشه معجزه بود پسر. یاد نره که دوربین فقط وقتی زنده است که قلب تماشاگر باهاش بتپه.",
                        audioSfxNotes = "Distant morning birds, faint city hum, cold wind rustling fabric",
                        estimatedSeconds = 15,
                        isStoryboarded = true
                    ),
                    ScriptScene(
                        projectId = masterProjectId,
                        sceneNumber = 3,
                        heading = "INT. EDITING SUITE 01 - CONTINUOUS\nداخلی. اتاق تدوین شماره یک - بلافاصله",
                        actionDescription = "صحنه‌های فیلم تولیدشده توسط موتور هوش مصنوعی یکی پس از دیگری بر پرده عریض سالن می‌نشینند. آریا و سهراب مبهوت هارمونی رنگ‌ها، نماهای متحرک و اصالت عاطفی اثر شده‌اند.",
                        dialogueText = "آریا: این فقط یک فیلم نیست سهراب... این اولین شاهکار مشترک انسان و آفریناست.",
                        charactersInvolved = "دکتر آریا, سهراب رادمنش",
                        mood = "Climactic Revelation, Euphoria",
                        cameraAngle = "Extreme Close-Up on Eyes, then Cut to Wide Screen",
                        cameraMotion = "Static Focus with Rapid Kinetic Screen Cuts",
                        lightingStyle = "Screen Glow Reflection, Pure Cinematic Ivory & Gold",
                        visualPrompt = "Close-up of human eyes reflecting brilliant cinematic frames in a dark screening theater, champagne gold light spill, emotional intensity, photorealistic",
                        audioVoiceoverText = "این فقط یک فیلم نیست سهراب... این اولین شاهکار مشترک انسان و آفریناست.",
                        audioSfxNotes = "Crescendo orchestral strings, cinematic sub-bass boom, analog film projector click",
                        estimatedSeconds = 12,
                        isStoryboarded = true
                    )
                )
            )

            // Seed Media Assets
            mediaDao.insertAsset(
                MediaAsset(
                    projectId = masterProjectId,
                    type = "POSTER",
                    title = "پوستر اصلی: راز آفرینا",
                    promptUsed = "Official luxury movie poster, 'THE SECRET OF AFRINA', silhouette of a director and glowing golden AI aura against deep space and cityscape, champagne gold typography, high aesthetics",
                    status = "Ready",
                    metadataInfo = "Aspect 2:3 • Ultra-HD"
                )
            )

            mediaDao.insertAsset(
                MediaAsset(
                    projectId = masterProjectId,
                    type = "STORYBOARD",
                    title = "شات بورد صحنه اول (آزمایشگاه)",
                    promptUsed = "Storyboard frame: Low angle dolly shot, obsidian laboratory, champagne gold holographic particles",
                    status = "Ready",
                    metadataInfo = "Aspect 16:9 • Shutter 1/48"
                )
            )

            mediaDao.insertAsset(
                MediaAsset(
                    projectId = masterProjectId,
                    type = "VOICEOVER",
                    title = "تراک صوتی دیالوگ صحنه اول",
                    promptUsed = "Persian deep cinematic voiceover, philosophical dialogue, 48kHz studio audio",
                    status = "Ready",
                    metadataInfo = "Audio Engine TTS Ready • 18 sec"
                )
            )

            // Seed Storyboard Shots (EXECUTION COMMAND 03)
            val shotDao = database.storyboardShotDao()
            shotDao.insertShots(
                listOf(
                    com.example.data.model.StoryboardShot(
                        projectId = masterProjectId,
                        sceneId = 1,
                        shotNumber = 1,
                        orderIndex = 1,
                        shotSize = "Wide Establishing Shot",
                        cameraAngle = "Low-Angle Hero",
                        cameraMovement = "Slow Dolly Push In",
                        focalLength = "24mm Cinema Prime",
                        lighting = "Chiaroscuro Noir with Champagne Gold Volumetric Rays",
                        locationSet = "Obsidian Neural Lab, Hologram Bay",
                        characterAction = "Dr. Arya places his coffee cup and stares at the golden code matrix",
                        dialogue = "آریا: داری رؤیا می‌بینی آفرینا؟",
                        durationSeconds = 6,
                        transition = "Fade In",
                        visualPrompt = "Cinematic film still, 24mm anamorphic, low angle establishing shot, obsidian tech lab, glowing champagne gold hologram",
                        isCompleted = true
                    ),
                    com.example.data.model.StoryboardShot(
                        projectId = masterProjectId,
                        sceneId = 1,
                        shotNumber = 2,
                        orderIndex = 2,
                        shotSize = "Medium Close-Up",
                        cameraAngle = "Eye Level",
                        cameraMovement = "Steadicam Orbit",
                        focalLength = "50mm Prime",
                        lighting = "Gold Rim Light on Face",
                        locationSet = "Workstation Terminal",
                        characterAction = "Dr. Arya leans toward the glass screen, eyes reflecting the golden light",
                        dialogue = "آفرینا: خلق کردن، چیزی جز بازآفرینی رؤیاهای تو نیست.",
                        durationSeconds = 8,
                        transition = "Cut",
                        visualPrompt = "Medium close-up of a contemplative scientist, titanium glasses reflecting golden matrix particles, 35mm film grain",
                        isCompleted = true
                    ),
                    com.example.data.model.StoryboardShot(
                        projectId = masterProjectId,
                        sceneId = 1,
                        shotNumber = 3,
                        orderIndex = 3,
                        shotSize = "Extreme Close-Up",
                        cameraAngle = "Slight Dutch Angle",
                        cameraMovement = "Static Macro Focus",
                        focalLength = "85mm Macro",
                        lighting = "Subtle Golden Specular Flare",
                        locationSet = "Quantum Core Interface",
                        characterAction = "Holographic lines pulse in synchronization with human heartbeat",
                        dialogue = "",
                        durationSeconds = 4,
                        transition = "Cross Dissolve",
                        visualPrompt = "Macro extreme close up of intricate glowing golden quantum threads woven into neural tapestry, photorealistic 8k",
                        isCompleted = true
                    )
                )
            )
        }
    }
}
