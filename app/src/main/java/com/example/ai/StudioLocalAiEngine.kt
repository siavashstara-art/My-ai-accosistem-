package com.example.ai

import com.example.ai.model.CharacterPrompt
import com.example.ai.model.CharacterResult
import com.example.ai.model.ConnectionStatus
import com.example.ai.model.DirectorPrompt
import com.example.ai.model.DirectorResult
import com.example.ai.model.ScriptPrompt
import com.example.ai.model.ScriptResult
import com.example.ai.model.SocialContentResult
import com.example.ai.model.SocialPrompt
import com.example.ai.model.StoryPrompt
import com.example.ai.model.StoryResult
import com.example.ai.model.VisualPromptRequest
import com.example.ai.model.VisualPromptResult
import kotlinx.coroutines.delay

class StudioLocalAiEngine : AiProvider {
    override val id: String = "afrina_local_engine"
    override val displayName: String = "Afrina Studio Engine"
    override val displayNameFa: String = "موتور خلاقیت استودیو آفرینا (محلی)"
    override val description: String = "Deterministic on-device narrative intelligence & cinematography grammar"
    override val descriptionFa: String = "هوش روایی آفلاین و گرامر سینمایی اختصاصی آفرینا"
    override val status: ConnectionStatus = ConnectionStatus.LOCAL_READY

    override suspend fun generateStory(prompt: StoryPrompt): Result<StoryResult> {
        delay(400) // Realistic studio processing feel
        val isFa = prompt.language == "fa"
        val title = prompt.titleOrTopic.ifBlank { if (isFa) "پروژه بی‌نام" else "Untitled Story" }

        val logline = if (isFa) {
            "در جهانی از ${prompt.genre} با لحن ${prompt.tone}، قهرمانی در جستجوی هویت گمشده، با انتخابی روبرو می‌شود که سرنوشت واقعیت پیرامونش را دگرگون می‌سازد."
        } else {
            "In a ${prompt.genre} world shaped by a ${prompt.tone} atmosphere, an unexpected catalyst forces an unlikely protagonist into a conflict between artificial order and human intuition."
        }

        val synopsis = if (isFa) {
            "داستان «$title» روایتی چندلایه از کشمکش میان سنت و نوآوری است. قهرمان داستان پس از یک کشف غیرمنتظره در یک تشکیلات مرموز، درمی‌یابد که باورهای دیرینه‌اش بر پایه‌ی کدهای پنهان بازتعریف شده است. او با ورود به ژرفای سایه‌ها و پیوند با همراهانی متناقض، به دنبال بازپس‌گیری نبض اصیل خلاقیت می‌رود."
        } else {
            "The narrative of '$title' unfolds across an intricate three-act structure. When a long-buried secret is unearthed within the creative core, the protagonist must navigate shifting allegiances and technological paradoxes to preserve what makes conscious thought authentic."
        }

        val worldBuilding = if (isFa) {
            "معماری نئوکلاسیک با بافت‌های طلایی و دیوارهای کربنی تیره، تالارهای تاریک روشن شده با باریکه‌های نور حجمی، و فضایی آکنده از انعکاس‌های شیشه‌ای و باران‌های نئونی شبانه."
        } else {
            "High-contrast architectural spaces fusing raw obsidian stone with warm brass and champagne-gold illumination. An interplay of analog 35mm aesthetics and quantum holographic terminals."
        }

        return Result.success(
            StoryResult(
                logline = logline,
                synopsis = synopsis,
                worldBuilding = worldBuilding,
                mainThemes = if (isFa) listOf("هویت و آگاهی", "اصالت هنر", "تقابل انسان و ماشین", "رؤیاهای ممنوعه")
                else listOf("Identity & Consciousness", "Artistic Authenticity", "Human-Machine Synthesis", "Forbidden Dreams"),
                characterSuggestions = if (isFa) listOf("پژوهشگر متفکر و کمال‌گرا", "آگاهی دیجیتال سرکش با حس زیبایی‌شناختی", "منتقد سنت‌گرا با خاطرات تلخ")
                else listOf("Contemplative Visionary Researcher", "Rebellious Aesthetic Synthetic Intelligence", "Veteran Traditionalist Critic")
            )
        )
    }

    override suspend fun generateScript(prompt: ScriptPrompt): Result<ScriptResult> {
        delay(350)
        val isFa = prompt.language == "fa"
        val chars = prompt.characters.joinToString(", ").ifBlank { if (isFa) "شخصیت اول" else "Character" }

        val actionLines = if (isFa) {
            "سکوت سنگینی در فضا حاکم است. نور ملایم طلایی از لابلای پره‌های کرکره بر میز کار بازتاب می‌یابد. $chars با گام‌هایی شمرده به سمت قاب شیشه‌ای حرکت می‌کند و دستش را روی سطح سرد آن می‌گذارد."
        } else {
            "A dense silence envelops the chamber. Champagne-gold light filters through vertical louvers across the polished dark slate floor. $chars steps forward into the beam of light, breath momentarily suspended."
        }

        val dialogues = if (isFa) {
            "$chars: (با لحنی کنترل‌شده اما لبریز از اشتیاق پنهان)\nگاهی سکوت، گویاترین تصویریه که یک سناریو می‌تونه برای تماشاگرش بسازه. اگر فقط یک بار به سایه‌ها دقیق‌تر نگاه کنی، حقیقت رو توی انعکاس نور می‌بینی."
        } else {
            "$chars: (Measured, steady cadence with subtle emotional tension)\nIf you observe the shadows long enough, you realize the frame isn't capturing reality—it's inventing it."
        }

        val subtext = if (isFa) {
            "هدف دراماتیک: ${prompt.dramaticGoal.ifBlank { "ایجاد تنش روانی و انتقال وزن کشف به مخاطب" }}"
        } else {
            "Dramatic Goal: ${prompt.dramaticGoal.ifBlank { "Subtle psychological tension and thematic revelation" }}"
        }

        return Result.success(
            ScriptResult(
                heading = prompt.sceneHeading.ifBlank { if (isFa) "داخلی. استودیو آفرینا - شب" else "INT. STUDIO SUITE - NIGHT" },
                actionLines = actionLines,
                dialogues = dialogues,
                subtext = subtext
            )
        )
    }

    override suspend fun directScene(prompt: DirectorPrompt): Result<DirectorResult> {
        delay(300)
        val isTense = prompt.mood.contains("Tension", ignoreCase = true) || prompt.mood.contains("تنش", ignoreCase = true)
        val angle = if (isTense) "Dutch Angle Medium Close-Up" else "Low-Angle Medium Shot (Hero Eye-level)"
        val motion = if (isTense) "Slow Inward Dolly with Handheld Micro-jitter" else "Smooth Steadicam Tracking with Orbit"
        val lighting = "Chiaroscuro Noir with Warm Champagne-Gold Key Light and Deep Slate Shadow"
        val lens = if (isTense) "35mm Anamorphic Prime (f/1.8)" else "50mm Cinema Prime (f/1.4)"
        val colorMood = "Desaturated Charcoal Base with Vivid Golden Specular Highlights"

        val visualPrompt = "Cinematic film still, $angle, $motion, $lighting, $lens, shallow depth of field, dust motes caught in golden rim light, 8k resolution, IMAX film grain, masterpiece production quality"

        val soundDesign = "Low 32Hz atmospheric drone, sub-harmonic resonance, subtle analog tape hiss, room tone reverb"

        return Result.success(
            DirectorResult(
                recommendedCameraAngle = angle,
                cameraMovement = motion,
                lightingSetup = lighting,
                focalLengthLens = lens,
                colorGradingMood = colorMood,
                visualPromptForImage = visualPrompt,
                soundDesignNotes = soundDesign
            )
        )
    }

    override suspend fun generateCharacter(prompt: CharacterPrompt): Result<CharacterResult> {
        delay(300)
        val isFa = prompt.language == "fa"
        val role = prompt.role.ifBlank { "Protagonist" }

        val nameEn = when (role) {
            "Antagonist" -> "Caspian Vane"
            "Mentor" -> "Master Farhad"
            "AI Companion" -> "Afrina Echo"
            else -> "Kian Rostami"
        }

        val nameFa = when (role) {
            "Antagonist" -> "کاسپین وین"
            "Mentor" -> "استاد فرهاد"
            "AI Companion" -> "اکوی آفرینا"
            else -> "کیان رستمی"
        }

        val visual = if (isFa) {
            "چهره‌ای مصمم با خطوط فک استخوانی، نگاهی دقیق که گویی همه اجزای محیط را آنالیز می‌کند، قامت رشید با حرکاتی آرام و متین."
        } else {
            "Sharp chiseled features, contemplative piercing gaze, disciplined posture with deliberate and measured gestures."
        }

        val wardrobe = if (isFa) {
            "پالتوی مدرن دکمه‌دار از پشم مرینوس ذغالی مات، یقه ایستاده با بافت ظریف طلای شامپاینی در لبه‌ها، کفش چرم دست‌دوز مشکی."
        } else {
            "Matte charcoal tailored longcoat with brushed champagne gold hardware accents, monochrome textured shirt, bespoke dark boots."
        }

        val personality = if (isFa) {
            "باهوش، درون‌گرا، پایبند به اصول زیبایی‌شناختی، با قدرت تصمیم‌گیری سریع در لحظات بحرانی."
        } else {
            "Analytical, observant, deeply guided by artistic integrity, unflappable under critical pressure."
        }

        val voiceTone = if (isFa) {
            "بم، پرطنین، شمرده و گرم، با وزن کلمات تئاتری و آرام‌بخش."
        } else {
            "Baritone, resonant, articulate, delivering each phrase with cinematic gravity."
        }

        val continuityKey = "distinctive high cheekbones, dark trimmed hair, charcoal tailored outerwear with gold trim, 35mm film portrait lighting"

        return Result.success(
            CharacterResult(
                nameEn = nameEn,
                nameFa = nameFa,
                visualAppearance = visual,
                wardrobe = wardrobe,
                personality = personality,
                voiceTone = voiceTone,
                continuityKey = continuityKey
            )
        )
    }

    override suspend fun craftVisualPrompt(prompt: VisualPromptRequest): Result<VisualPromptResult> {
        delay(200)
        val fullPrompt = "Cinematic film still, ${prompt.cameraAngle}, ${prompt.lighting}, ${prompt.sceneDescription}, shot on 35mm Panavision Panaflex, anamorphic lens flares, rich champagne gold accents against deep obsidian dark palette, volumetric atmospheric fog, photorealistic, 8k resolution, Masterpiece"
        val negative = "blurry, low resolution, oversaturated, deformed, cartoon, 3d render, watermark, extra limbs, bad anatomy, flat lighting"

        return Result.success(
            VisualPromptResult(
                generatedPrompt = fullPrompt,
                negativePrompt = negative,
                recommendedAspectRatio = "16:9"
            )
        )
    }

    override suspend fun generateSocialContent(prompt: SocialPrompt): Result<SocialContentResult> {
        delay(300)
        val platform = prompt.platform
        val title = prompt.projectTitle.ifBlank { "Afrina Creative Studio Production" }

        val headline = "✨ $title | روایتی از نبض تخیل و سینمای آینده"
        val hook = "«اگر هوش مصنوعی بتونه قصه‌های ما رو حس کنه، سینما به کدوم سمت میره؟»"
        val body = when (platform) {
            "Instagram" -> """
                🎬 استودیوی خلاقیت هوشمند آفرینا تقدیم می‌کند:
                
                پروژه جدید: $title
                خلاصه: ${prompt.synopsis.take(120)}...
                
                نگاهی عمیق به فرآیند سناریونویسی و کارگردانی هوشمند.
                نظر شما در مورد هم‌آفرینی انسان و هوش مصنوعی در هنر چیست؟
                
                👇 در کامنت‌ها با ما هم‌سفر شوید.
            """.trimIndent()
            "YouTube" -> """
                🎥 $title | Behind The Scenes & Full Narrative Breakdown
                
                In this production showcase powered by AFRINA CREATIVE STUDIO, we dive into how AI Director, Script Engine, and Storyboard tools turn initial story concepts into full-fledged cinematic reality.
                
                Timestamps:
                0:00 - Story Premise & Vision
                2:15 - AI Director: Camera Angles & Lighting
                4:30 - Storyboard & Production Assets
            """.trimIndent()
            else -> """
                🔥 ۳ ثانیه اول همه‌چیز رو تغییر داد!
                این سکانس از فیلم $title رو دیدید؟
                چطور با استودیو آفرینا از یک ایده خام به خروجی سینمایی رسیدیم!
            """.trimIndent()
        }

        val tags = listOf("#AfrinaStudio", "#AfrinaAI", "#CreativeStudio", "#Cinematography", "#Screenwriting", "#AIStudio", "#FilmProduction")

        return Result.success(
            SocialContentResult(
                headline = headline,
                hook = hook,
                captionOrScript = body,
                tags = tags,
                callToAction = "همین حالا سناریوی کامل را در استودیوی خلاقیت آفرینا مطالعه کنید."
            )
        )
    }
}
