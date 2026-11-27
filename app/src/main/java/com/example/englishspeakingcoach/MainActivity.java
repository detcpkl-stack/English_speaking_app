package com.example.englishspeakingcoach;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root, content;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView status;
    private EditText answerInput;
    private SharedPreferences prefs;
    private int lessonIndex = 0, quizIndex = 0, score = 0;
    private final String[] prompts = {
        "Hello! How are you today?",
        "Please introduce yourself.",
        "What do you like to do in your free time?",
        "Tell me about your hometown.",
        "What did you do yesterday?"
    };
    private final String[][] vocab = {
        {"Confident","आत्मविश्वासी","I feel confident when I practise."},
        {"Improve","सुधारना","I want to improve my English."},
        {"Opportunity","अवसर","This is a good opportunity."},
        {"Habit","आदत","Reading is a good habit."},
        {"Polite","विनम्र","Please be polite to everyone."},
        {"Journey","यात्रा","Learning is a long journey."},
        {"Practice","अभ्यास","Practice English every day."},
        {"Curious","जिज्ञासु","I am curious about new things."},
        {"Describe","वर्णन करना","Can you describe your city?"},
        {"Achieve","प्राप्त करना","You can achieve your goals."}
    };
    private final String[] questions = {
        "Choose the correct sentence: ",
        "Which word means 'अवसर'?",
        "Complete: She ___ to school every day.",
        "Choose the polite request:",
        "What is the past tense of 'go'?"
    };
    private final String[][] options = {
        {"He go to school.","He goes to school.","He going school."},
        {"Opportunity","Habit","Journey"},
        {"go","goes","going"},
        {"Give me water.","Water now!","Could I have some water, please?"},
        {"goed","went","gone"}
    };
    private final int[] correct = {1,0,1,2,1};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("coach", MODE_PRIVATE);
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(Locale.forLanguageTag("en-IN"));
        });
        buildShell();
        showHome();
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(12));
        root.setBackgroundColor(0xFFF4F7FB);
        setContentView(root);
        TextView title = new TextView(this);
        title.setText("English Speaking Coach");
        title.setTextSize(24); title.setTextColor(0xFF17365D); title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(14));
        root.addView(title);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        String[] tabs = {"Home","Speak","Words","Quiz"};
        for (String tab : tabs) {
            Button button = new Button(this); button.setText(tab); button.setTextSize(12);
            button.setAllCaps(false);
            button.setOnClickListener(v -> {
                if (tab.equals("Home")) showHome();
                else if (tab.equals("Speak")) showSpeak();
                else if (tab.equals("Words")) showWords();
                else showQuiz();
            });
            nav.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        root.addView(nav);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(12), 0, dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private void clear(String heading) {
        content.removeAllViews();
        TextView h = new TextView(this); h.setText(heading); h.setTextSize(21);
        h.setTextColor(0xFF17365D); h.setPadding(0, dp(8), 0, dp(12)); content.addView(h);
    }
    private void text(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(0xFF243447); t.setPadding(0, dp(7), 0, dp(7)); content.addView(t);
    }
    private Button button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        content.addView(b, new LinearLayout.LayoutParams(-1, dp(52)));
        b.setOnClickListener(v -> action.run()); return b;
    }
    private void showHome() {
        clear("Your daily English practice");
        int days = prefs.getInt("days", 1), completed = prefs.getInt("completed", 0);
        text("Welcome! Build confidence with a little practice every day.", 16);
        text("Daily plan", 18);
        text("1. Speak for 5 minutes\n2. Learn 10 useful words\n3. Complete a short grammar quiz", 16);
        text("Practice sessions completed: " + completed, 16);
        text("Vocabulary: 10 beginner-friendly words with Hindi meanings.", 14);
        button("Start speaking practice", this::showSpeak);
        button("Learn today's words", this::showWords);
        button("Take a quick quiz", this::showQuiz);
    }
    private void showSpeak() {
        clear("Speaking practice");
        String prompt = prompts[lessonIndex % prompts.length];
        text("Read the question, listen to it, then answer in English.", 15);
        text("Today's speaking topic", 16);
        TextView p = new TextView(this); p.setText(prompt); p.setTextSize(20);
        p.setTextColor(0xFF0B6E69); p.setPadding(0, dp(12), 0, dp(12)); content.addView(p);
        button("Listen to question", () -> speak(prompt));
        answerInput = new EditText(this); answerInput.setHint("Your answer will appear here");
        answerInput.setMinLines(3); answerInput.setGravity(Gravity.TOP);
        content.addView(answerInput, new LinearLayout.LayoutParams(-1, dp(120)));
        button("🎙 Speak / answer", this::startListening);
        status = new TextView(this); status.setText("Tip: Speak clearly in a quiet place.");
        status.setTextSize(14); content.addView(status);
        button("Next topic", () -> { lessonIndex++; showSpeak(); });
        button("Mark practice complete", () -> {
            prefs.edit().putInt("completed", prefs.getInt("completed",0)+1).apply();
            Toast.makeText(this, "Practice saved!", Toast.LENGTH_SHORT).show(); showHome();
        });
    }
    private void speak(String value) {
        if (tts != null) tts.speak(value, TextToSpeech.QUEUE_FLUSH, null, "coach_prompt");
    }
    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.setText("Speech recognition is not available on this device. Check that a speech service is installed.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 10); return;
        }
        try {
            if (recognizer != null) recognizer.destroy();
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { status.setText("Listening…"); }
                public void onBeginningOfSpeech() { status.setText("I can hear you…"); }
                public void onRmsChanged(float r) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() { status.setText("Processing speech…"); }
                public void onError(int e) { status.setText("Could not recognise speech. Please try again."); }
                public void onResults(Bundle b) {
                    ArrayList<String> results = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (results != null && !results.isEmpty()) {
                        answerInput.setText(results.get(0));
                        status.setText("Recognised. Listen to your answer and practise again.");
                        speak(results.get(0));
                    }
                }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle p) {}
            });
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English");
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
            recognizer.startListening(intent);
        } catch (Exception ex) { status.setText("Unable to start microphone: " + ex.getMessage()); }
    }
    private void showWords() {
        clear("Daily vocabulary");
        text("Learn each word, its Hindi meaning, and an example sentence.", 15);
        for (String[] w : vocab) {
            TextView card = new TextView(this);
            card.setText(w[0] + " — " + w[1] + "\n" + w[2] + "\nTap to hear pronunciation");
            card.setTextSize(16); card.setTextColor(0xFF243447);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 0, 0, dp(8)); content.addView(card, lp);
            card.setOnClickListener(v -> speak(w[0] + ". " + w[2]));
        }
    }
    private void showQuiz() {
        clear("Grammar and vocabulary quiz");
        if (quizIndex >= questions.length) quizIndex = 0;
        text("Question " + (quizIndex+1) + " of " + questions.length, 14);
        text(questions[quizIndex], 18);
        final int q = quizIndex;
        for (int i=0; i<3; i++) {
            final int choice = i;
            button(options[q][i], () -> {
                if (choice == correct[q]) {
                    score++; Toast.makeText(this, "Correct! Well done.", Toast.LENGTH_SHORT).show();
                } else Toast.makeText(this, "Good try. Correct answer: " + options[q][correct[q]], Toast.LENGTH_LONG).show();
                quizIndex++;
                if (quizIndex >= questions.length) {
                    prefs.edit().putInt("lastScore", score).apply();
                    clear("Quiz completed");
                    text("Your score: " + score + " / " + questions.length, 22);
                    text("Keep practising. Mistakes help you learn!", 16);
                    score = 0; quizIndex = 0;
                    button("Try quiz again", this::showQuiz);
                    button("Back to home", this::showHome);
                } else showQuiz();
            });
        }
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 10 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startListening();
        else if (status != null) status.setText("Microphone permission is needed for speaking practice.");
    }
    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
