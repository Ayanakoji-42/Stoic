package com.example.data.seed

internal data class OriginalPreviewLesson(
    val principleStatement: String,
    val essence: String,
    val lifeInPractice: String,
    val stoicResponse: String,
    val takeItForward: String,
    val actionQuestion: String,
    val deeperExplanation: String,
    val audioDurationSeconds: Int
)

/**
 * Original Stage 1 preview prose for representative lessons across all three disciplines.
 * None of these passages quote or reproduce copyrighted translations from The Daily Stoic.
 * All remaining days in the 366-day index are honestly labeled INDEX_ONLY until authored in Stage 2.
 */
internal object StageOnePreviewContent {
    val byDay: Map<Int, OriginalPreviewLesson> = mapOf(
        1 to OriginalPreviewLesson(
            principleStatement = "Divide every moment cleanly between what depends on your own character and what does not.",
            essence = "Clarity begins with an honest boundary. External outcomes, weather, delays, and other people's opinions belong outside your command; your judgment, effort, and conduct belong entirely inside it.",
            lifeInPractice = "Before reacting to a schedule shift or a sharp message today, pause and silently sort the facts into two columns: what you must choose next, and what you must simply meet.",
            stoicResponse = "When frustration rises over something unchangeable, withdraw energy from complaint and invest it completely in your next deliberate action.",
            takeItForward = "A quiet mind does not conquer every circumstance; it stops spending force on battles it was never meant to fight.",
            actionQuestion = "Which single situation today is draining your energy despite lying outside your direct choice?",
            deeperExplanation = "Epictetus framed moral maturity around prohairesis—our faculty of reasoned choice. In Aristotelian terms, practical wisdom (phronesis) similarly directs attention to what can actually be deliberated about and altered through action.",
            audioDurationSeconds = 195
        ),
        2 to OriginalPreviewLesson(
            principleStatement = "True study is measured by steadier conduct, not by accumulated facts.",
            essence = "Learning philosophy is not preparation for trivia or argument; it is training to become steadier, freer from fear, and harder to pull off balance.",
            lifeInPractice = "Choose one principle you already understand intellectually and test it deliberately inside a real conversation, meeting, or chore before the day closes.",
            stoicResponse = "Whenever you feel tempted to read more instead of applying what you know, close the page and act on one plain truth.",
            takeItForward = "Freedom belongs to the person who practices wisdom until it becomes reflex.",
            actionQuestion = "Which lesson do you already know well enough to turn into a concrete habit today?",
            deeperExplanation = "Classical schools viewed ethics as a craft (techne). Just as a carpenter demonstrates understanding through the table he builds rather than speeches about wood, a student shows mastery through composed behavior.",
            audioDurationSeconds = 180
        ),
        32 to OriginalPreviewLesson(
            principleStatement = "Composure under provocation is a sharper form of strength than anger.",
            essence = "Rage feels forceful in the moment, yet it surrenders your steering wheel to whoever triggered it. Calmness preserves both judgment and dignity.",
            lifeInPractice = "Notice the physical rise of impatience today—tight shoulders, faster speech, heat—and delay your answer by three slow breaths.",
            stoicResponse = "Refuse to trade your equilibrium for someone else's carelessness; answer firmly without raising your temperature.",
            takeItForward = "Strength is quiet when weak impulses shout to be obeyed.",
            actionQuestion = "Where can you replace an immediate sharp reaction with a calm, measured reply today?",
            deeperExplanation = "Both Stoic ethics and Aristotle's doctrine of the mean reject unbridled rage. While Aristotle recognized rightful firmness against injustice, both traditions insist reason—not heat—must hold the reins.",
            audioDurationSeconds = 185
        ),
        60 to OriginalPreviewLesson(
            principleStatement = "Let go of excess wants so your hand can move freely again.",
            essence = "Trying to grasp every ambition, comfort, and approval simultaneously traps us in anxiety. Narrowing desire restores agility and peace.",
            lifeInPractice = "Remove one non-essential commitment, alert, or purchase desire from your list today and give full care to what remains.",
            stoicResponse = "When urgency insists you must have more right now, ask whether you can live well—and work clearly—without it.",
            takeItForward = "Simplicity is not deprivation; it is reclaiming the room required to breathe.",
            actionQuestion = "Which single want could you loosen your grip on today to regain focus?",
            deeperExplanation = "Moderation (sophrosyne) frees attention from endless craving. In the rare leap-day slot of the calendar, pausing to release excess makes the entire coming month lighter.",
            audioDurationSeconds = 175
        ),
        122 to OriginalPreviewLesson(
            principleStatement = "Let your daily conduct speak more clearly than your stated ideals.",
            essence = "Character requires no costume, slogan, or announcement. It becomes visible in kept promises, plain honesty, and steady work done when nobody applauds.",
            lifeInPractice = "Complete one quiet responsibility today—returning something on time, listening without interrupting, fixing a small flaw—without mentioning it to anyone.",
            stoicResponse = "When you feel the urge to explain what you stand for, return instead to doing the task immediately in front of you.",
            takeItForward = "Action is the only reliable translation of principle.",
            actionQuestion = "What one small act today would demonstrate your values without needing words?",
            deeperExplanation = "Musonius Rufus insisted philosophy lives in daily discipline, not rhetorical polish. Aristotle echoes this: virtue is forged by repeatedly performing just and restrained acts until they become second nature.",
            audioDurationSeconds = 190
        ),
        182 to OriginalPreviewLesson(
            principleStatement = "Every impediment supplies raw material for practicing a specific virtue.",
            essence = "External setbacks can block a particular route, yet they cannot block your intention to act patiently, creatively, or honestly in response.",
            lifeInPractice = "Take the most inconvenient problem on your calendar today and name the exact quality it invites you to train—patience, thrift, clarity, or courage.",
            stoicResponse = "Rather than asking why an obstacle appeared, ask what constructive move it now makes possible.",
            takeItForward = "A resilient mind turns interruptions into training grounds.",
            actionQuestion = "Which current frustration can you reframe as an exercise in a virtue you want to build?",
            deeperExplanation = "Stoics call this turning the matter inside out with a 'reserve clause'—acting with full commitment while staying prepared to redirect immediately when circumstances shift.",
            audioDurationSeconds = 205
        ),
        183 to OriginalPreviewLesson(
            principleStatement = "Do your assigned work faithfully regardless of how others perform theirs.",
            essence = "Duty is simplified when you stop policing everyone else's conduct. Whether the room rewards excellence or ignores it, your standard stays intact.",
            lifeInPractice = "Identify the single obligation you have been delaying because conditions feel unfair, and move it forward cleanly right now.",
            stoicResponse = "Meet cynicism and distraction with consistent reliability; let your own steadiness set the standard.",
            takeItForward = "Fidelity to small duties builds unshakeable self-respect.",
            actionQuestion = "What honest piece of your work needs your undivided attention today?",
            deeperExplanation = "The Stoic idea of kathekon—appropriate action—anchors ethics in concrete roles: parent, colleague, citizen, friend. Fulfilling each role carefully creates order from the inside out.",
            audioDurationSeconds = 180
        ),
        245 to OriginalPreviewLesson(
            principleStatement = "Build inner steadiness while conditions are still favorable.",
            essence = "Good fortune is borrowed and shifting. A mind trained in discipline and gratitude withstands sudden reversals far better than one built only on comfort.",
            lifeInPractice = "Practice one brief act of voluntary simplicity today—a plain meal, a quiet walk without a phone, or completing a task before seeking comfort.",
            stoicResponse = "Appreciate ease when it visits, yet never mistake comfort for permanence or security.",
            takeItForward = "Fortitude is forged in ordinary days long before crisis arrives.",
            actionQuestion = "Which small comfort can you step back from briefly today to strengthen your self-command?",
            deeperExplanation = "Stoic endurance pairs with Aristotle's view of courage: neither reckless indifference nor fragile avoidance, but calm steadiness calibrated by reason.",
            audioDurationSeconds = 190
        ),
        275 to OriginalPreviewLesson(
            principleStatement = "Keep honesty, fairness, and restraint active while time remains yours.",
            essence = "Virtue is not a monument reserved for extraordinary occasions. Like a steady lamp, it belongs in ordinary hours—in tone of voice, small fairness, and patient listening.",
            lifeInPractice = "Extend one deliberate kindness today toward someone who can offer you no advantage in return.",
            stoicResponse = "When irritation invites sarcasm or coldness, answer instead with plain courtesy and genuine goodwill.",
            takeItForward = "A well-lived day leaves the people around you slightly steadier than you found them.",
            actionQuestion = "Who around you today could benefit from a quiet gesture of fairness or patience?",
            deeperExplanation = "Marcus Aurelius repeatedly tied personal excellence to the common good (koinon). In Stoic cosmology and Aristotelian civic ethics alike, human beings flourish in community, never in isolation.",
            audioDurationSeconds = 185
        ),
        306 to OriginalPreviewLesson(
            principleStatement = "Start from reality as it actually stands, not from how you wished it had gone.",
            essence = "Fighting a fact that has already happened drains the strength required to respond wisely. Clear acceptance restores footing and opens the next honorable step.",
            lifeInPractice = "Acknowledge one disappointment or constraint plainly today without rehearsing 'if only' scenarios in your head.",
            stoicResponse = "Replace protest with cooperation with reality: accept the fact, protect your poise, and choose the best next move.",
            takeItForward = "Peace arrives the moment we stop arguing with the past.",
            actionQuestion = "What unchangeable fact are you still resisting that you could calmly accept today?",
            deeperExplanation = "Acceptance is not passivity. Stoic assent clears away futile resentment so that rational agency can work directly with actual conditions.",
            audioDurationSeconds = 195
        ),
        362 to OriginalPreviewLesson(
            principleStatement = "Never let your resolve give way while you still have the strength to continue.",
            essence = "Fatigue, discouragement, and minor setbacks often whisper that it is time to lower our standards or surrender our character. Yet the body and circumstances are rarely the first to break—it is the spirit that asks to quit too early. Steadiness means guarding our integrity, patience, and sense of duty right up to the end of a long day or a demanding season.",
            lifeInPractice = "When tiredness or irritation appears late in the day, resist the shortcut of snapping at someone, abandoning a commitment, or drifting into distraction. Finish the final hour cleanly, with the same care you brought to the first.",
            stoicResponse = "Acknowledge exhaustion honestly, rest when rest is due, and refuse to let weariness rewrite your principles. Your effort may be quiet and unhurried, yet it remains unbroken.",
            takeItForward = "Endurance is measured less by how brightly we start than by how faithfully we hold our character when the road grows heavy.",
            actionQuestion = "Where today are you tempted to lower your standard out of fatigue, and what small act of steadiness will keep you whole?",
            deeperExplanation = "Marcus Aurelius wrote Meditations 6.29 near the northern frontier while carrying illness, imperial strain, and relentless responsibility. Paired with Aristotle's teaching on perseverance (karteria) and mature character, the lesson reminds us that moral energy is sustained by small, deliberate acts of fidelity—never by waiting for effortless days.",
            audioDurationSeconds = 210
        ),
        366 to OriginalPreviewLesson(
            principleStatement = "Close contemplation with concrete action while this day is still yours.",
            essence = "Collecting notes, quotations, and insights only helps if they change how you live. At some point, reading pauses and deliberate rescue of your own attention and habits begins.",
            lifeInPractice = "Select one principle you wrote down or revisited this year and put a specific action around it for tomorrow morning.",
            stoicResponse = "Step past procrastination gently and decisively—begin the one right habit you have waited too long to start.",
            takeItForward = "Less consumption. More contemplation. More action.",
            actionQuestion = "What single principle from your reflections will you carry directly into tomorrow morning's first hour?",
            deeperExplanation = "Both Epictetus and Marcus Aurelius warned against turning philosophy into a notebook hobby. The entire 366-day cycle returns us to the same practical test: did these thoughts make our choices clearer and kinder today?",
            audioDurationSeconds = 200
        )
    )
}
