package com.example.englishspeakingcoach;

import android.Manifest;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.OutputStreamWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout content;
    TextToSpeech tts;
    SpeechRecognizer recognizer;
    TextView status;
    EditText answerBox;
    String course = "Beginner to Advanced English";
    int lesson = 0, quizIndex = 0, score = 0, completed = 0;
    ExecutorService wordExecutor = Executors.newSingleThreadExecutor();
    SharedPreferences wordPrefs;
    TextView wordTitle, wordMeaning, wordExample, wordPronunciation, wordStatus;
    Button newWordButton;
    String liveWord = "";
    EditText teacherInput;
    TextView teacherResult, teacherStatus;
    Button teacherCheckButton;
    String prompt = "Introduce yourself in English.";
    final String[] courses = {"Beginner to Advanced English", "Daily Conversation English", "Office & Professional English"};
    final String[][] lessons = {
        {"Greetings and introductions", "Everyday sentences", "Talking about your routine", "Asking questions", "Past, present and future", "Describing people and places", "Giving opinions", "Long conversations"},
        {"At home and with family", "Shopping and asking prices", "Restaurant conversations", "Travel and directions", "Talking on the phone", "Meeting new people", "Plans and invitations", "Everyday problem solving"},
        {"Introducing yourself at work", "Speaking with colleagues", "Meetings and discussions", "Professional phone calls", "Polite communication", "Explaining a problem", "Presentations", "Job interview practice"}
    };
    final String[][] prompts = {
        {"Say hello and introduce yourself. Tell me your name and where you are from.", "Describe your morning routine using five sentences.", "Talk about what you did yesterday and what you will do tomorrow."},
        {"Imagine you are meeting a neighbour. Start a friendly conversation.", "You are shopping. Ask the shopkeeper the price and request another size.", "Order a meal politely at a restaurant."},
        {"Introduce yourself to a new colleague on your first day at work.", "Ask your colleague for an update on a task politely.", "Explain a work problem and suggest a practical solution."}
    };
    final String[][] words = {
        {"Confident", "आत्मविश्वासी", "I feel confident when I practise."}, {"Improve", "सुधारना", "I want to improve my English."},
        {"Opportunity", "अवसर", "This is a good opportunity."}, {"Habit", "आदत", "Reading is a good habit."},
        {"Polite", "विनम्र", "Please be polite to everyone."}, {"Journey", "यात्रा", "Learning is a long journey."},
        {"Practice", "अभ्यास", "Practice English every day."}, {"Curious", "जिज्ञासु", "I am curious about new things."},
        {"Describe", "वर्णन करना", "Can you describe your city?"}, {"Achieve", "प्राप्त करना", "You can achieve your goals."}
    };
    final String[] questions = {"Choose the correct sentence:", "Which word means 'अवसर'?", "Complete: She ___ to school every day.", "Choose the polite request:", "What is the past tense of 'go'?"};
    final String[][] options = {{"He go to school.", "He goes to school.", "He going school."}, {"Opportunity", "Habit", "Journey"}, {"go", "goes", "going"}, {"Give me water.", "Water now!", "Could I have some water, please?"}, {"goed", "went", "gone"}};
    final int[] correct = {1, 0, 1, 2, 1};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        wordPrefs = getSharedPreferences("dynamic_words", MODE_PRIVATE);
        tts = new TextToSpeech(this, r -> { if (r == TextToSpeech.SUCCESS) tts.setLanguage(Locale.forLanguageTag("en-IN")); });
        LinearLayout outer = new LinearLayout(this); outer.setOrientation(LinearLayout.VERTICAL); outer.setPadding(16, 12, 16, 12); outer.setBackgroundColor(0xFFF4F7FB); setContentView(outer);
        TextView title = new TextView(this); title.setText("English Speaking Coach"); title.setTextSize(23); title.setTextColor(0xFF17365D); title.setGravity(Gravity.CENTER); title.setPadding(0, 8, 0, 12); outer.addView(title);
        LinearLayout nav = new LinearLayout(this);
        String[] tabs = {"Home", "Courses", "Speak", "Words", "Teacher", "Quiz"};
        for (String tab : tabs) { Button b1 = new Button(this); b1.setText(tab); b1.setAllCaps(false); b1.setTextSize(10); nav.addView(b1, new LinearLayout.LayoutParams(0, 48, 1)); b1.setOnClickListener(v -> { switch(tab) { case "Home": home(); break; case "Courses": showCourses(); break; case "Speak": showSpeaking(); break; case "Words": showWords(); break; case "Teacher": showTeacher(); break; default: showQuiz(); } }); }
        outer.addView(nav); ScrollView scroll = new ScrollView(this); content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(0, 10, 0, 18); scroll.addView(content); outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1)); home();
    }
    int courseIndex() { return course.startsWith("Daily") ? 1 : course.startsWith("Office") ? 2 : 0; }
    void heading(String s) { content.removeAllViews(); TextView t = new TextView(this); t.setText(s); t.setTextSize(21); t.setTextColor(0xFF17365D); t.setPadding(0, 8, 0, 12); content.addView(t); }
    void line(String s, int size) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(0xFF243447); t.setPadding(0, 7, 0, 7); content.addView(t); }
    void button(String s, Runnable action) { Button b = new Button(this); b.setText(s); b.setAllCaps(false); content.addView(b, new LinearLayout.LayoutParams(-1, 50)); b.setOnClickListener(v -> action.run()); }
    void home() { heading("Your English learning dashboard"); line("Learn to speak confidently in everyday life and at work.", 16); line("Three learning paths", 18); line("• Beginner to Advanced English\n• Daily Conversation English\n• Office & Professional English", 16); line("Completed practice sessions: " + completed, 15); line("Selected course: " + course, 15); button("Explore courses", this::showCourses); button("Start speaking practice", this::showSpeaking); button("Learn vocabulary", this::showWords); button("Take grammar quiz", this::showQuiz); button("AI English Teacher", this::showTeacher); }
    void showCourses() { heading("Choose your English course"); line("Select a course to see its practical lessons.", 15); for (String c : courses) button(c, () -> { course = c; lesson = 0; showLessons(); }); line("Beginner to Advanced: build from basic sentences to fluent conversations.\n\nDaily Conversation: practise shopping, travel, restaurants and everyday situations.\n\nOffice & Professional: practise meetings, presentations, workplace communication and interviews.", 15); }
    void showLessons() { int c = courseIndex(); heading(course); line("Choose a lesson to practise.", 15); for (int i = 0; i < lessons[c].length; i++) { final int n = i; button("Lesson " + (i + 1) + ": " + lessons[c][i], () -> { lesson = n; prompt = prompts[c][n % prompts[c].length]; showSpeaking(); }); } button("Back to courses", this::showCourses); }
    void showSpeaking() { int c = courseIndex(); heading("Speaking practice"); line("Course: " + course, 14); line("Lesson: " + lessons[c][lesson % lessons[c].length], 16); line("Listen to the question, then answer in English.", 15); line(prompt, 19); button("Listen to question", () -> say(prompt)); answerBox = new EditText(this); answerBox.setHint("Your spoken answer will appear here"); answerBox.setMinLines(3); content.addView(answerBox, new LinearLayout.LayoutParams(-1, 116)); button("🎙 Speak / answer", this::listen); status = new TextView(this); status.setText("Tip: Speak clearly and use complete sentences."); content.addView(status); button("Next lesson", () -> { lesson++; showLessons(); }); button("Mark practice complete", () -> { completed++; Toast.makeText(this, "Practice saved!", Toast.LENGTH_SHORT).show(); home(); }); }
    void say(String s) { if (tts != null) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "coach_prompt"); }
    void listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { status.setText("Speech recognition service is not available on this phone."); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 10); return; }
        try { if (recognizer != null) recognizer.destroy(); recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle b) { status.setText("Listening…"); } public void onBeginningOfSpeech() { status.setText("I can hear you…"); }
                public void onRmsChanged(float f) {} public void onBufferReceived(byte[] b) {} public void onEndOfSpeech() { status.setText("Processing speech…"); }
                public void onError(int e) { status.setText("Could not recognise speech. Please try again."); }
                public void onResults(Bundle b) { ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); if (r != null && !r.isEmpty()) { answerBox.setText(r.get(0)); status.setText("Speech recognised. Listen and repeat to practise."); say(r.get(0)); } }
                public void onPartialResults(Bundle b) {} public void onEvent(int i, Bundle b) {}
            });
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN"); i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English"); recognizer.startListening(i);
        } catch (Exception e) { status.setText("Unable to start microphone: " + e.getMessage()); }
    }
    void showWords() {
        heading("Live English word of the day");
        line("Words are fetched live from online word and dictionary services, not from a fixed list.", 15);
        wordTitle = new TextView(this); wordTitle.setText("Loading a new English word…");
        wordTitle.setTextSize(24); wordTitle.setTextColor(0xFF0B6E69); wordTitle.setPadding(0,16,0,8); content.addView(wordTitle);
        wordPronunciation = new TextView(this); wordPronunciation.setTextSize(14); content.addView(wordPronunciation);
        wordMeaning = new TextView(this); wordMeaning.setText("Meaning will appear here."); wordMeaning.setTextSize(17); wordMeaning.setTextColor(0xFF243447); wordMeaning.setPadding(0,12,0,12); content.addView(wordMeaning);
        wordExample = new TextView(this); wordExample.setTextSize(16); wordExample.setPadding(0,8,0,12); content.addView(wordExample);
        wordStatus = new TextView(this); wordStatus.setText("Connecting to the dictionary…"); wordStatus.setTextSize(13); content.addView(wordStatus);
        newWordButton = new Button(this); newWordButton.setText("Get another new word"); newWordButton.setAllCaps(false); content.addView(newWordButton,new LinearLayout.LayoutParams(-1,50));
        newWordButton.setOnClickListener(v -> loadDynamicWord());
        button("Listen to word", () -> { if (!liveWord.isEmpty()) say(liveWord); });
        loadDynamicWord();
    }

    void loadDynamicWord() {
        if (wordStatus == null) return;
        wordStatus.setText("Finding a fresh word and its meaning…"); wordTitle.setText("Loading…"); wordMeaning.setText(""); wordExample.setText("");
        if (newWordButton != null) newWordButton.setEnabled(false);
        wordExecutor.execute(() -> {
            String foundWord=null, meaning=null, hindiMeaning=null, example=null, phonetic="", error=null;
            for (int attempt=0; attempt<4 && foundWord==null; attempt++) {
                HttpURLConnection randomConnection=null;
                try {
                    randomConnection=(HttpURLConnection)new URL("https://random-word-api.herokuapp.com/word?number=1").openConnection();
                    randomConnection.setConnectTimeout(10000); randomConnection.setReadTimeout(10000); randomConnection.setRequestProperty("User-Agent","EnglishSpeakingCoach/2.1");
                    JSONArray randomArray=new JSONArray(readResponse(randomConnection));
                    String candidate=randomArray.getString(0).trim().toLowerCase(Locale.US);
                    HttpURLConnection dictionaryConnection=null;
                    try {
                        dictionaryConnection=(HttpURLConnection)new URL("https://api.dictionaryapi.dev/api/v2/entries/en/"+candidate).openConnection();
                        dictionaryConnection.setConnectTimeout(10000); dictionaryConnection.setReadTimeout(10000); dictionaryConnection.setRequestProperty("User-Agent","EnglishSpeakingCoach/2.1");
                        JSONArray entries=new JSONArray(readResponse(dictionaryConnection)); JSONObject entry=entries.getJSONObject(0);
                        phonetic=entry.optString("phonetic",""); JSONArray phonetics=entry.optJSONArray("phonetics");
                        if(phonetic.isEmpty() && phonetics!=null) for(int p=0;p<phonetics.length();p++){String ph=phonetics.getJSONObject(p).optString("text","");if(!ph.isEmpty()){phonetic=ph;break;}}
                        JSONObject firstMeaning=entry.getJSONArray("meanings").getJSONObject(0); String part=firstMeaning.optString("partOfSpeech","Word");
                        JSONObject definition=firstMeaning.getJSONArray("definitions").getJSONObject(0);
                        meaning=part+": "+definition.optString("definition","Definition unavailable.");
                        hindiMeaning=translateToHindi(meaning);
                        example=definition.optString("example",""); if(example.isEmpty()) example="Make your own sentence using the word \""+candidate+"\".";
                        foundWord=candidate;
                    } finally { if(dictionaryConnection!=null)dictionaryConnection.disconnect(); }
                } catch(Exception ex){error=ex.getMessage();} finally {if(randomConnection!=null)randomConnection.disconnect();}
            }
            final String rw=foundWord, rm=meaning, rh=hindiMeaning, re=example, rp=phonetic, err=error;
            runOnUiThread(() -> {
                if(isFinishing() || wordStatus==null)return;
                if(rw!=null){liveWord=rw;wordTitle.setText(rw.substring(0,1).toUpperCase(Locale.US)+rw.substring(1));wordPronunciation.setText(rp.isEmpty()?"":"Pronunciation: "+rp);wordMeaning.setText("Meaning in English\n"+rm+"\n\nहिंदी अर्थ\n"+(rh==null||rh.isEmpty()?"हिंदी अर्थ उपलब्ध नहीं है।":rh));wordExample.setText("Example\n"+re);wordStatus.setText("Updated just now • Live dictionary");wordPrefs.edit().putString("last_word",rw).apply();}
                else{wordTitle.setText("Could not load a live word");wordMeaning.setText("Please check your internet connection and try again.");wordExample.setText("");wordStatus.setText("Dictionary service unavailable. "+(err==null?"":err));}
                if(newWordButton!=null)newWordButton.setEnabled(true);
            });
        });
    }

    String translateToHindi(String text) {
        HttpURLConnection connection = null;
        try {
            String query = URLEncoder.encode(text, "UTF-8");
            URL url = new URL("https://api.mymemory.translated.net/get?q=" + query + "&langpair=en|hi");
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("User-Agent", "EnglishSpeakingCoach/2.2");
            JSONObject response = new JSONObject(readResponse(connection));
            JSONObject data = response.optJSONObject("responseData");
            return data == null ? "" : data.optString("translatedText", "");
        } catch (Exception ignored) {
            return "";
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    String readResponse(HttpURLConnection connection) throws Exception {
        int code=connection.getResponseCode(); java.io.InputStream stream=(code>=200&&code<300)?connection.getInputStream():connection.getErrorStream();
        if(stream==null)throw new Exception("HTTP error "+code);
        BufferedReader reader=new BufferedReader(new InputStreamReader(stream,"UTF-8"));StringBuilder response=new StringBuilder();String line;
        while((line=reader.readLine())!=null)response.append(line);reader.close();
        if(code<200||code>=300)throw new Exception("Dictionary returned HTTP "+code);return response.toString();
    }


    void showTeacher() {
        heading("AI English Teacher");
        line("Speak or type a sentence. The teacher checks grammar, suggests corrections and explains the issue in English and Hindi.", 15);
        teacherInput = new EditText(this);
        teacherInput.setHint("Example: He go to office yesterday.");
        teacherInput.setTextSize(16);
        teacherInput.setMinLines(3);
        teacherInput.setGravity(Gravity.TOP);
        content.addView(teacherInput, new LinearLayout.LayoutParams(-1, 120));
        button("🎙 Speak my sentence", this::listenForTeacher);
        teacherCheckButton = new Button(this);
        teacherCheckButton.setText("Check grammar and explain");
        teacherCheckButton.setAllCaps(false);
        content.addView(teacherCheckButton, new LinearLayout.LayoutParams(-1, 52));
        teacherCheckButton.setOnClickListener(v -> checkTeacherSentence());
        teacherStatus = new TextView(this);
        teacherStatus.setText("Internet connection is required for grammar checking.");
        teacherStatus.setTextSize(13);
        content.addView(teacherStatus);
        teacherResult = new TextView(this);
        teacherResult.setTextSize(16);
        teacherResult.setTextColor(0xFF243447);
        teacherResult.setPadding(0, 12, 0, 12);
        content.addView(teacherResult);
        button("Listen to corrected sentence", () -> {
            if (teacherResult != null) {
                String value = teacherResult.getText().toString();
                int a = value.indexOf("Correct sentence:");
                if (a >= 0) {
                    String spoken = value.substring(a + "Correct sentence:".length()).trim();
                    int end = spoken.indexOf("\\n");
                    if (end >= 0) spoken = spoken.substring(0, end);
                    if (!spoken.isEmpty()) say(spoken);
                }
            }
        });
    }

    void listenForTeacher() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            teacherStatus.setText("Speech recognition service is unavailable on this phone.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 11);
            return;
        }
        try {
            if (recognizer != null) recognizer.destroy();
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle b) { teacherStatus.setText("Listening…"); }
                public void onBeginningOfSpeech() { teacherStatus.setText("Speak naturally in English…"); }
                public void onRmsChanged(float f) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { teacherStatus.setText("Converting speech to text…"); }
                public void onError(int e) { teacherStatus.setText("Speech was not recognised. Please try again."); }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty()) {
                        teacherInput.setText(r.get(0));
                        teacherStatus.setText("Your sentence is ready. Tap Check grammar and explain.");
                    }
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int i, Bundle b) {}
            });
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your English sentence");
            recognizer.startListening(i);
        } catch (Exception e) { teacherStatus.setText("Could not start microphone: " + e.getMessage()); }
    }

    void checkTeacherSentence() {
        final String original = teacherInput.getText().toString().trim();
        if (original.isEmpty()) {
            teacherInput.setError("Please speak or type a sentence first.");
            return;
        }
        teacherCheckButton.setEnabled(false);
        teacherStatus.setText("Checking grammar… Please wait.");
        teacherResult.setText("");
        wordExecutor.execute(() -> {
            String result;
            try { result = requestGrammarFeedback(original); }
            catch (Exception e) { result = "ERROR: " + e.getMessage(); }
            final String display = result;
            runOnUiThread(() -> {
                if (teacherStatus == null || isFinishing()) return;
                teacherResult.setText(display);
                teacherStatus.setText(display.startsWith("ERROR:")
                        ? "Could not check this sentence. Check internet and try again."
                        : "Grammar check complete.");
                teacherCheckButton.setEnabled(true);
            });
        });
    }

    String requestGrammarFeedback(String original) throws Exception {
        URL url = new URL("https://api.languagetool.org/v2/check");
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        try {
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setConnectTimeout(15000);
            c.setReadTimeout(20000);
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            String data = "text=" + URLEncoder.encode(original, "UTF-8") + "&language=en-US";
            OutputStreamWriter writer = new OutputStreamWriter(c.getOutputStream(), "UTF-8");
            writer.write(data); writer.flush(); writer.close();
            String jsonText = readResponse(c);
            JSONObject response = new JSONObject(jsonText);
            JSONArray matches = response.optJSONArray("matches");
            String corrected = original;
            ArrayList<String> notes = new ArrayList<>();
            ArrayList<JSONObject> ordered = new ArrayList<>();
            if (matches != null) {
                for (int i = 0; i < matches.length(); i++) ordered.add(matches.getJSONObject(i));
            }
            // Apply replacement offsets from right to left so earlier offsets remain valid.
            Collections.sort(ordered, (a, b) -> Integer.compare(b.optInt("offset"), a.optInt("offset")));
            for (JSONObject match : ordered) {
                int offset = match.optInt("offset");
                int length = match.optInt("length");
                JSONArray replacements = match.optJSONArray("replacements");
                if (offset >= 0 && length >= 0 && offset + length <= corrected.length()
                        && replacements != null && replacements.length() > 0) {
                    String replacement = replacements.getJSONObject(0).optString("value", "");
                    if (!replacement.isEmpty()) corrected = corrected.substring(0, offset) + replacement + corrected.substring(offset + length);
                }
            }
            StringBuilder out = new StringBuilder();
            out.append("Your sentence:\n").append(original).append("\n\n");
            out.append("Correct sentence:\n").append(corrected).append("\n\n");
            if (ordered.isEmpty()) {
                out.append("English: Great work! No grammar or spelling issue was detected.\n");
                out.append("हिन्दी: बहुत अच्छा! इस वाक्य में कोई स्पष्ट व्याकरण या वर्तनी की गलती नहीं मिली।\n");
            } else {
                out.append("TEACHER'S EXPLANATION / शिक्षक की व्याख्या\n");
                int shown = Math.min(ordered.size(), 8);
                for (int i = ordered.size() - 1; i >= ordered.size() - shown; i--) {
                    JSONObject match = ordered.get(i);
                    JSONObject rule = match.optJSONObject("rule");
                    String message = match.optString("message", "Please review this part of the sentence.");
                    String category = "Grammar";
                    if (rule != null) {
                        JSONObject cat = rule.optJSONObject("category");
                        if (cat != null) category = cat.optString("name", "Grammar");
                    }
                    int off = match.optInt("offset");
                    int len = match.optInt("length");
                    String fragment = (off >= 0 && len >= 0 && off + len <= original.length())
                            ? original.substring(off, off + len) : "";
                    out.append("\nIssue ").append(shown - (ordered.size() - 1 - i)).append(" — ").append(category).append("\n");
                    if (!fragment.isEmpty()) out.append("Text: ").append(fragment).append("\n");
                    out.append("English: ").append(message).append("\n");
                    out.append("हिन्दी: ").append(hindiExplanation(category, message)).append("\n");
                    JSONArray reps = match.optJSONArray("replacements");
                    if (reps != null && reps.length() > 0) out.append("Suggestion: ").append(reps.getJSONObject(0).optString("value", "")).append("\n");
                }
                if (ordered.size() > shown) out.append("\nMore issues were found; showing the first ").append(shown).append(".\n");
            }
            out.append("\nPractice tip: Read the corrected sentence aloud three times.\n")
               .append("अभ्यास सुझाव: सही वाक्य को तीन बार ज़ोर से बोलकर अभ्यास करें।");
            return out.toString();
        } finally { c.disconnect(); }
    }

    String hindiExplanation(String category, String message) {
        String c = category.toLowerCase(Locale.US);
        String m = message.toLowerCase(Locale.US);
        if (c.contains("typ") || m.contains("spelling") || m.contains("misspell"))
            return "इस शब्द की वर्तनी सही नहीं लग रही है। सुझाए गए सही शब्द का प्रयोग करें और उसकी spelling याद करें।";
        if (m.contains("article") || m.contains("a/an") || m.contains("the "))
            return "इस जगह a, an या the जैसे article का सही प्रयोग ज़रूरी है। संज्ञा के पहले सही article लगाएँ।";
        if (m.contains("verb") || m.contains("tense") || m.contains("agreement") || m.contains("singular") || m.contains("plural"))
            return "यह क्रिया (verb), काल (tense) या subject-verb agreement से जुड़ी गलती है। Subject के अनुसार verb का सही रूप चुनें।";
        if (m.contains("comma") || m.contains("punctuation") || m.contains("capital"))
            return "यह विराम-चिह्न या बड़े अक्षर के प्रयोग से जुड़ी गलती है। वाक्य की शुरुआत में capital letter और अंत में उचित punctuation लगाएँ।";
        if (c.contains("style") || c.contains("redund") || c.contains("wordiness"))
            return "वाक्य को अधिक स्वाभाविक और स्पष्ट बनाने के लिए यह सुझाव दिया गया है। सुझाए गए शब्दों से वाक्य बेहतर होगा।";
        return "इस हिस्से में व्याकरण या भाषा के प्रयोग की समस्या हो सकती है। सुझाए गए विकल्प को देखें और सही वाक्य के साथ तुलना करें।";
    }

    void showQuiz() { heading("Grammar and vocabulary quiz"); if (quizIndex >= questions.length) quizIndex = 0; line("Question " + (quizIndex + 1) + " of " + questions.length, 14); line(questions[quizIndex], 18); final int q = quizIndex; for (int j = 0; j < 3; j++) { final int ch = j; button(options[q][j], () -> { if (ch == correct[q]) { score++; Toast.makeText(this, "Correct! Well done.", Toast.LENGTH_SHORT).show(); } else Toast.makeText(this, "Correct answer: " + options[q][correct[q]], Toast.LENGTH_LONG).show(); quizIndex++; if (quizIndex >= questions.length) { heading("Quiz completed"); line("Your score: " + score + " / " + questions.length, 22); line("Keep practising every day!", 16); score = 0; quizIndex = 0; button("Try again", this::showQuiz); button("Home", this::home); } else showQuiz(); }); } }
    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) { super.onRequestPermissionsResult(r, p, g); if ((r == 10 || r == 11) && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) { if (r == 10) listen(); else listenForTeacher(); } else if (status != null) status.setText("Microphone permission is required for speaking practice."); }
    @Override protected void onDestroy() { if (recognizer != null) recognizer.destroy(); if (tts != null) { tts.stop(); tts.shutdown(); } super.onDestroy(); }
}
