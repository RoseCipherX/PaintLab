package com.example.paintlab;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity
        implements SensorEventListener {

    // PAINTLAB COLOR PALETTE

    private final int CREAM = Color.parseColor("#F7F2E8");
    private final int SAGE = Color.parseColor("#345345");
    private final int MUTED_SAGE = Color.parseColor("#64776A");

    // USER PREFERENCES

    private String paintingLevel = "";
    private String paintMedium = "";
    private String currentPage = "Home";

    private boolean soundEnabled = true;

    private LinearLayout screen;
    private SharedPreferences preferences;

    // SOUND AND MOTION SENSOR

    private ToneGenerator toneGenerator;
    private SensorManager sensorManager;
    private Sensor accelerometer;

    private long lastShakeTime = 0;

    private Runnable resetMixingLab;

    // APPLICATION STARTUP

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(SAGE);
        getWindow().setNavigationBarColor(SAGE);

        preferences = getSharedPreferences(
                "PaintLabPreferences", MODE_PRIVATE);

        paintingLevel = preferences.getString("level", "");
        paintMedium = preferences.getString("medium", "");

        soundEnabled = preferences.getBoolean("sound", true);

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {

            accelerometer = sensorManager.getDefaultSensor(
                    Sensor.TYPE_ACCELEROMETER);
        }

        // Modern Android back navigation

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        navigateBack();
                    }
                });

        showHome();
    }

    // ACTIVITY LIFECYCLE

    @Override
    protected void onResume() {

        super.onResume();

        if (sensorManager != null &&
                accelerometer != null) {

            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {

        if (sensorManager != null) {

            sensorManager.unregisterListener(this);
        }

        if (toneGenerator != null) {

            toneGenerator.stopTone();
        }

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        if (toneGenerator != null) {

            toneGenerator.release();
            toneGenerator = null;
        }

        super.onDestroy();
    }

    // SOUND FUNCTIONALITY

    private void playConfirmationSound() {

        if (!soundEnabled) {
            return;
        }

        try {

            if (toneGenerator == null) {

                toneGenerator = new ToneGenerator(
                        AudioManager.STREAM_MUSIC, 55);
            }

            toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_ACK, 180);

        } catch (RuntimeException exception) {

            // Continue working if audio is unavailable.
        }
    }

    // ACCELEROMETER SENSOR

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() !=
                Sensor.TYPE_ACCELEROMETER) {

            return;
        }

        if (!currentPage.equals("Mixing") ||
                resetMixingLab == null) {

            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double acceleration =
                Math.sqrt(x * x + y * y + z * z)
                        / SensorManager.GRAVITY_EARTH;

        long now = SystemClock.elapsedRealtime();

        if (acceleration > 2.3 &&
                now - lastShakeTime > 1500) {

            lastShakeTime = now;

            resetMixingLab.run();

            playConfirmationSound();

            Toast.makeText(
                    this,
                    "Mixing Lab reset!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAccuracyChanged(
            Sensor sensor, int accuracy) {

        // No additional action required.
    }

    // HOME SCREEN

    private void showHome() {

        currentPage = "Home";
        resetMixingLab = null;

        setContentView(R.layout.activity_main);

        applyInsets(findViewById(R.id.main));

        Button levelButton =
                findViewById(R.id.btnPaintingLevel);

        levelButton.setOnClickListener(
                v -> showPaintingLevels());
    }

    // PAINTING LEVEL SELECTION

    private void showPaintingLevels() {

        currentPage = "Levels";

        createScreen(
                "Painting Level",
                "Every artist starts somewhere. Choose the level that best describes you.");

        addButton("Beginner",
                () -> selectLevel("Beginner"));

        addDescription(
                "Learn the fundamentals of painting.");

        addButton("Intermediate",
                () -> selectLevel("Intermediate"));

        addDescription(
                "Improve your skills and explore new techniques.");

        addButton("Advanced",
                () -> selectLevel("Advanced"));

        addDescription(
                "Refine your techniques and artistic expression.");

        addButton("Back to Home", this::showHome);
    }

    private void selectLevel(String level) {

        paintingLevel = level;

        preferences.edit()
                .putString("level", level)
                .apply();

        showPaintMediums();
    }

    // PAINTING MEDIUM SELECTION

    private void showPaintMediums() {

        currentPage = "Mediums";

        createScreen(
                "Choose Your Paint",
                "Which painting medium would you like to explore?");

        addDescription(
                "Selected level: " + paintingLevel);

        addButton("Acrylic",
                () -> selectMedium("Acrylic"));

        addDescription(
                "Versatile, vibrant and fast-drying.");

        addButton("Oil",
                () -> selectMedium("Oil"));

        addDescription(
                "Rich colors and extended blending time.");

        addButton("Watercolor",
                () -> selectMedium("Watercolor"));

        addDescription(
                "Transparent colors and delicate washes.");

        addButton("Gouache",
                () -> selectMedium("Gouache"));

        addDescription(
                "Opaque colors with a matte finish.");

        addButton("Back", this::showPaintingLevels);
    }

    private void selectMedium(String medium) {

        paintMedium = medium;

        preferences.edit()
                .putString("medium", medium)
                .apply();

        showStudio();
    }

    // PERSONALIZED PAINTING STUDIO

    private void showStudio() {

        currentPage = "Studio";

        createScreen(
                "Your Painting Studio",
                "Explore lessons and techniques tailored to your painting journey.");

        addDescription(
                "Painting Level: " + paintingLevel);

        addDescription(
                "Painting Medium: " + paintMedium);

        addHeading("Your Learning Progress");

        addDescription(
                getCompletedLessons()
                        + " of 4 lessons completed");

        addButton("Painting Lessons", this::showLessons);

        addButton("Color Theory", this::showColorTheory);

        addButton("Mixing Lab", this::showMixingLab);

        addHeading("Studio Settings");

        Switch soundSwitch = new Switch(this);

        soundSwitch.setText("Confirmation Sounds");

        soundSwitch.setTextColor(SAGE);

        soundSwitch.setTextSize(16);

        soundSwitch.setChecked(soundEnabled);

        soundSwitch.setPadding(
                0, dp(12), 0, dp(12));

        screen.addView(soundSwitch);

        soundSwitch.setOnCheckedChangeListener(
                (button, checked) -> {

                    soundEnabled = checked;

                    preferences.edit()
                            .putBoolean("sound", checked)
                            .apply();
                });

        addButton("Change Painting Medium",
                this::showPaintMediums);

        addButton("Change Painting Level",
                this::showPaintingLevels);

        addButton("Back to Home", this::showHome);
    }

    // PAINTING LESSONS

    private void showLessons() {

        currentPage = "Lessons";

        createScreen(
                "Painting Lessons",
                paintingLevel + " · " + paintMedium);

        addDescription(
                "Practice each lesson using your physical painting supplies. Mark the lesson complete when you finish.");

        if (paintingLevel.equals("Beginner")) {

            addLesson(
                    0,
                    "Essential Supplies",
                    "Gather your paints, brushes, palette, suitable painting surface and cleaning supplies.\n\n"
                            + "Start with a small selection of colors and a few different brush sizes.");

            addLesson(
                    1,
                    "Basic Brush Techniques",
                    "1. Load a small amount of paint onto your brush.\n"
                            + "2. Practice straight and curved lines.\n"
                            + "3. Use light pressure for thin strokes.\n"
                            + "4. Increase pressure for broader strokes.\n"
                            + "5. Repeat until your strokes feel controlled.");

            addLesson(
                    2,
                    "Your First Painting",
                    "1. Choose a simple subject, such as an apple or flower.\n"
                            + "2. Sketch the basic shapes.\n"
                            + "3. Mix your main colors.\n"
                            + "4. Establish the largest shapes.\n"
                            + "5. Add shadows, highlights and final details.");

        } else if (paintingLevel.equals("Intermediate")) {

            addLesson(
                    0,
                    "Blending Techniques",
                    "1. Choose two related colors.\n"
                            + "2. Place them beside one another.\n"
                            + "3. Gradually introduce intermediate mixtures.\n"
                            + "4. Use controlled brush movements to soften the transition.");

            addLesson(
                    1,
                    "Light and Shadow",
                    "1. Identify the direction of your light source.\n"
                            + "2. Establish the brightest and darkest areas.\n"
                            + "3. Mix intermediate values.\n"
                            + "4. Use gradual transitions to create volume.");

            addLesson(
                    2,
                    "Creating Textures",
                    "Experiment with dry brushing, stippling and layering.\n\n"
                            + "Create separate texture samples on a practice surface before applying them to your artwork.");

        } else {

            addLesson(
                    0,
                    "Advanced Composition",
                    "Establish a strong focal point. Use contrast, leading lines, negative space and balance to guide the viewer through your artwork.");

            addLesson(
                    1,
                    "Atmospheric Perspective",
                    "1. Establish foreground, middle ground and background.\n"
                            + "2. Reduce contrast and detail in distant objects.\n"
                            + "3. Adjust distant colors to reflect atmospheric conditions.\n"
                            + "4. Strengthen foreground details.");

            addLesson(
                    2,
                    "Realism and Detail",
                    "Study proportions, light direction, reflected color and edge quality. Compare your painting with your reference throughout the process.");
        }

        String mediumLesson;

        switch (paintMedium) {

            case "Acrylic":

                mediumLesson =
                        "Acrylic dries quickly.\n\n"
                                + "Work in manageable sections and build your painting in layers. Use acrylic medium when appropriate. Clean your brushes with water before the paint dries.";
                break;

            case "Oil":

                mediumLesson =
                        "Oil paint has an extended working time.\n\n"
                                + "Use this time to blend colors and refine edges. Work with appropriate materials and ventilation. Follow product instructions for cleanup and safely dispose of oil-soaked materials.";
                break;

            case "Watercolor":

                mediumLesson =
                        "Use suitable watercolor paper.\n\n"
                                + "Practice controlling water, preserving highlights and building transparent washes from light to dark.";
                break;

            case "Gouache":

                mediumLesson =
                        "Gouache produces opaque, matte colors.\n\n"
                                + "Adjust the water and paint consistency. Allow layers to dry and avoid excessive brushing that may reactivate earlier layers.";
                break;

            default:

                mediumLesson =
                        "Select a painting medium to begin.";
        }

        addLesson(
                3,
                "Working with " + paintMedium,
                mediumLesson);

        addButton("Back to Studio", this::showStudio);
    }

    // INDIVIDUAL LESSON AND COMPLETION TRACKING

    private void addLesson(
            int lessonNumber,
            String title,
            String description) {

        addHeading(title);

        addDescription(description);

        int imageResource = 0;

switch (title) {

    case "Essential Supplies":
        imageResource = R.drawable.painting_supplies;
        break;

    case "Basic Brush Techniques":
    case "Creating Textures":
        imageResource = R.drawable.brush_techniques;
        break;

    case "Light and Shadow":
        imageResource = R.drawable.light_and_shadow;
        break;

    case "Atmospheric Perspective":
        imageResource = R.drawable.atmospheric_perspective;
        break;
}

if (imageResource != 0) {

    android.widget.ImageView illustration =
            new android.widget.ImageView(this);

    illustration.setImageResource(imageResource);

    illustration.setAdjustViewBounds(true);

    illustration.setScaleType(
            android.widget.ImageView.ScaleType.FIT_CENTER);

    illustration.setContentDescription(
            title + " educational illustration");

    LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);

    imageParams.setMargins(0, dp(8), 0, dp(16));

    screen.addView(illustration, imageParams);
}

String key = lessonKey(lessonNumber);

        CheckBox completed = new CheckBox(this);

        completed.setText("Mark Lesson Complete");

        completed.setTextColor(SAGE);

        completed.setTextSize(16);

        completed.setChecked(
                preferences.getBoolean(key, false));

        completed.setPadding(
                0, dp(8), 0, dp(16));

        screen.addView(completed);

        completed.setOnCheckedChangeListener(
                (button, checked) -> {

                    preferences.edit()
                            .putBoolean(key, checked)
                            .apply();

                    if (checked) {

                        playConfirmationSound();

                        Toast.makeText(
                                this,
                                "Great work, Artist!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private String lessonKey(int number) {

        return "completed_"
                + paintingLevel + "_"
                + paintMedium + "_"
                + number;
    }

    private int getCompletedLessons() {

        int completed = 0;

        for (int i = 0; i < 4; i++) {

            if (preferences.getBoolean(
                    lessonKey(i), false)) {

                completed++;
            }
        }

        return completed;
    }

    // COLOR THEORY

    private void showColorTheory() {

        currentPage = "Theory";

        createScreen(
                "Color Theory",
                "Explore how colors work together.");

        addHeading("Interactive Color Wheel");

        addDescription(
                "Tap a color on the wheel to discover its category and complementary color.");

        TextView colorInformation =
                new TextView(this);

        colorInformation.setTextSize(18);

        colorInformation.setTextColor(SAGE);

        colorInformation.setGravity(Gravity.CENTER);

        colorInformation.setPadding(
                dp(12), dp(20), dp(12), dp(20));

        ColorWheelView colorWheel =
                new ColorWheelView(this);

        screen.addView(
                colorWheel,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(300)));

        screen.addView(colorInformation);

        colorWheel.setInformationView(colorInformation);

        addHeading("Primary Colors");

        addDescription(
                "Red, yellow and blue are the primary colors in the traditional RYB painting model.");

        addHeading("Secondary Colors");

        addDescription(
                "Orange, green and violet are created by mixing primary colors.");

        addHeading("Tertiary Colors");

        addDescription(
                "A tertiary color is created by mixing a primary color with an adjacent secondary color.");

        addHeading("Complementary Colors");

        addDescription(
                "Colors opposite each other on the wheel create strong visual contrast.");

        addHeading("Analogous Colors");

        addDescription(
                "Colors next to each other on the wheel can create visual harmony.");

        addHeading("Warm and Cool Colors");

        addDescription(
                "Red, orange and yellow are generally warm colors. Blue, green and violet are generally cool colors.");

        addHeading("Tints, Shades and Tones");

        addDescription(
                "Add white to create a tint, black to create a shade, and gray to create a tone.");

        addButton("Back to Studio", this::showStudio);
    }

    // INTERACTIVE COLOR WHEEL

    private class ColorWheelView extends View {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF bounds = new RectF();

        private final String[] colorNames = {

                "Red", "Red-orange", "Orange",
                "Yellow-orange", "Yellow", "Yellow-green",
                "Green", "Blue-green", "Blue",
                "Blue-violet", "Violet", "Red-violet"
        };

        private final int[] wheelColors = {

                Color.parseColor("#CF3434"),
                Color.parseColor("#E96C30"),
                Color.parseColor("#F29429"),
                Color.parseColor("#F3BC32"),
                Color.parseColor("#F2DA43"),
                Color.parseColor("#A0B83D"),
                Color.parseColor("#41894B"),
                Color.parseColor("#328E90"),
                Color.parseColor("#3265B0"),
                Color.parseColor("#5546A0"),
                Color.parseColor("#854AA5"),
                Color.parseColor("#B53E79")
        };

        private int selectedColor = 0;

        private TextView informationView;

        public ColorWheelView(Context context) {

            super(context);

            setClickable(true);

            setContentDescription(
                    "Interactive traditional painting color wheel");
        }

        public void setInformationView(TextView view) {

            informationView = view;

            updateInformation();
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {

            super.onDraw(canvas);

            float centerX = getWidth() / 2f;

            float centerY = getHeight() / 2f;

            float radius = Math.min(
                    getWidth(), getHeight()) / 2f - dp(12);

            if (radius <= 0) {

                return;
            }

            bounds.set(
                    centerX - radius,
                    centerY - radius,
                    centerX + radius,
                    centerY + radius);

            for (int i = 0; i < 12; i++) {

                paint.setStyle(Paint.Style.FILL);

                paint.setColor(wheelColors[i]);

                canvas.drawArc(
                        bounds,
                        -105 + i * 30,
                        30,
                        true,
                        paint);

                paint.setStyle(Paint.Style.STROKE);

                paint.setStrokeWidth(dp(1));

                paint.setColor(CREAM);

                canvas.drawArc(
                        bounds,
                        -105 + i * 30,
                        30,
                        true,
                        paint);
            }

            paint.setStyle(Paint.Style.STROKE);

            paint.setStrokeWidth(dp(4));

            paint.setColor(SAGE);

            canvas.drawArc(
                    bounds,
                    -105 + selectedColor * 30,
                    30,
                    true,
                    paint);

            paint.setStyle(Paint.Style.FILL);

            paint.setColor(CREAM);

            canvas.drawCircle(
                    centerX,
                    centerY,
                    radius * 0.35f,
                    paint);

            paint.setColor(SAGE);

            paint.setTextAlign(Paint.Align.CENTER);

            paint.setTextSize(dp(14));

            paint.setTypeface(Typeface.DEFAULT_BOLD);

            canvas.drawText(
                    "Color",
                    centerX,
                    centerY - dp(3),
                    paint);

            canvas.drawText(
                    "Wheel",
                    centerX,
                    centerY + dp(15),
                    paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            if (event.getAction() ==
                    MotionEvent.ACTION_DOWN) {

                return true;
            }

            if (event.getAction() ==
                    MotionEvent.ACTION_UP) {

                float x =
                        event.getX() - getWidth() / 2f;

                float y =
                        event.getY() - getHeight() / 2f;

                float radius = Math.min(
                        getWidth(), getHeight()) / 2f
                        - dp(12);

                double distance = Math.hypot(x, y);

                if (distance <= radius &&
                        distance >= radius * 0.35f) {

                    double angle =
                            Math.toDegrees(Math.atan2(y, x));

                    angle = (angle + 105 + 360) % 360;

                    selectedColor = (int) (angle / 30);

                    updateInformation();

                    invalidate();

                    performClick();
                }

                return true;
            }

            return super.onTouchEvent(event);
        }

        @Override
        public boolean performClick() {

            super.performClick();

            return true;
        }

        private void updateInformation() {

            String category;

            if (selectedColor % 4 == 0) {

                category = "Primary color";

            } else if (selectedColor % 2 == 0) {

                category = "Secondary color";

            } else {

                category = "Tertiary color";
            }

            int opposite = (selectedColor + 6) % 12;

            if (informationView != null) {

                informationView.setText(
                        colorNames[selectedColor]
                                + "\n"
                                + category
                                + "\n\nComplementary color: "
                                + colorNames[opposite]);
            }
        }
    }

    // INTERACTIVE MIXING LAB

    private void showMixingLab() {

        currentPage = "Mixing";

        createScreen(
                "Mixing Lab",
                "Experiment with paint combinations before mixing them on your real palette.");

        String[] colors = {

                "Red", "Yellow", "Blue",
                "White", "Black"
        };

        addHeading("Choose Your First Color");

        Spinner firstColor = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        colors);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        firstColor.setAdapter(adapter);

        screen.addView(
                firstColor,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(55)));

        addHeading("Choose Your Second Color");

        Spinner secondColor = new Spinner(this);

        secondColor.setAdapter(adapter);

        secondColor.setSelection(1);

        screen.addView(
                secondColor,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(55)));

        TextView result = new TextView(this);

        result.setText(
                "Your mixed color will appear here.");

        result.setTextColor(SAGE);

        result.setTextSize(18);

        result.setGravity(Gravity.CENTER);

        result.setPadding(
                dp(15), dp(15), dp(15), dp(15));

        addButton("Mix Colors", () -> {

            String first = firstColor
                    .getSelectedItem().toString();

            String second = secondColor
                    .getSelectedItem().toString();

            int mixedColor = mixPaint(first, second);

            result.setBackgroundColor(mixedColor);

            int brightness =
                    (Color.red(mixedColor) * 299
                            + Color.green(mixedColor) * 587
                            + Color.blue(mixedColor) * 114)
                            / 1000;

            result.setTextColor(
                    brightness > 145
                            ? Color.BLACK
                            : Color.WHITE);

            result.setText(
                    first + " + " + second
                            + "\n\n"
                            + getMixtureName(first, second));

            playConfirmationSound();
        });

        LinearLayout.LayoutParams resultParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(130));

        resultParams.setMargins(
                0, dp(15), 0, dp(15));

        screen.addView(result, resultParams);

        // Shared reset action for button and sensor

        resetMixingLab = () -> {

            firstColor.setSelection(0);

            secondColor.setSelection(1);

            result.setBackgroundColor(CREAM);

            result.setTextColor(SAGE);

            result.setText(
                    "Your mixed color will appear here.");
        };

        addButton("Reset", () -> {

            if (resetMixingLab != null) {

                resetMixingLab.run();
            }
        });

        if (accelerometer != null) {

            addDescription(
                    "Tip: Shake your phone to reset the Mixing Lab.");

        } else {

            addDescription(
                    "Motion sensor unavailable. Use the Reset button instead.");
        }

        addHeading("About Color Mixing");

        addDescription(
                "These are approximate educational color previews based on the traditional RYB model. Actual paint mixtures depend on pigments, proportions and painting medium.");

        addButton("Back to Studio", this::showStudio);
    }

    // COLOR MIXING LOGIC

    private int mixPaint(String first, String second) {

        if (first.equals(second)) {

            return getPaintColor(first);
        }

        if (isPair(first, second, "Red", "Yellow")) {

            return Color.parseColor("#E88932");
        }

        if (isPair(first, second, "Yellow", "Blue")) {

            return Color.parseColor("#559B52");
        }

        if (isPair(first, second, "Blue", "Red")) {

            return Color.parseColor("#8056A5");
        }

        int color1 = getPaintColor(first);

        int color2 = getPaintColor(second);

        return Color.rgb(
                (Color.red(color1) + Color.red(color2)) / 2,
                (Color.green(color1) + Color.green(color2)) / 2,
                (Color.blue(color1) + Color.blue(color2)) / 2);
    }

    private String getMixtureName(
            String first, String second) {

        if (first.equals(second)) {

            return first;
        }

        if (isPair(first, second, "Red", "Yellow")) {

            return "Orange";
        }

        if (isPair(first, second, "Yellow", "Blue")) {

            return "Green";
        }

        if (isPair(first, second, "Blue", "Red")) {

            return "Violet";
        }

        if (isPair(first, second, "White", "Black")) {

            return "Gray";
        }

        if (first.equals("White") ||
                second.equals("White")) {

            return "Tint — lighter color";
        }

        if (first.equals("Black") ||
                second.equals("Black")) {

            return "Shade — darker color";
        }

        return "Mixed Color";
    }

    private boolean isPair(
            String first,
            String second,
            String a,
            String b) {

        return (first.equals(a) && second.equals(b))
                || (first.equals(b) && second.equals(a));
    }

    private int getPaintColor(String name) {

        switch (name) {

            case "Red":
                return Color.parseColor("#CF3434");

            case "Yellow":
                return Color.parseColor("#F2DA43");

            case "Blue":
                return Color.parseColor("#3265B0");

            case "White":
                return Color.WHITE;

            case "Black":
                return Color.BLACK;

            default:
                return Color.GRAY;
        }
    }

    // REUSABLE SCREEN LAYOUT

    private void createScreen(
            String title, String subtitle) {

        resetMixingLab = null;

        ScrollView scrollView = new ScrollView(this);

        scrollView.setBackgroundColor(CREAM);

        scrollView.setFillViewport(true);

        screen = new LinearLayout(this);

        screen.setOrientation(LinearLayout.VERTICAL);

        screen.setPadding(
                dp(24), dp(24), dp(24), dp(24));

        scrollView.addView(screen);

        setContentView(scrollView);

        applyInsets(scrollView);

        TextView logo = new TextView(this);

        logo.setText("🎨");

        logo.setTextSize(32);

        logo.setGravity(Gravity.CENTER);

        screen.addView(logo);

        TextView appName = new TextView(this);

        appName.setText("PaintLab");

        appName.setTextSize(32);

        appName.setTextColor(SAGE);

        appName.setTypeface(null, Typeface.BOLD);

        appName.setGravity(Gravity.CENTER);

        screen.addView(appName);

        TextView tagline = new TextView(this);

        tagline.setText("Learn. Mix. Create.");

        tagline.setTextSize(16);

        tagline.setTextColor(MUTED_SAGE);

        tagline.setGravity(Gravity.CENTER);

        tagline.setPadding(0, 0, 0, dp(20));

        screen.addView(tagline);

        addHeading(title);

        addDescription(subtitle);
    }

    // REUSABLE ROUNDED BUTTON

    private void addButton(
            String text, Runnable action) {

        Button button = new Button(this);

        button.setText(text);

        button.setTextSize(16);

        button.setTextColor(Color.WHITE);

        button.setAllCaps(false);

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(SAGE);

        background.setCornerRadius(dp(30));

        button.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        button.setMinHeight(dp(56));

        button.setPadding(
                dp(12), dp(12), dp(12), dp(12));

        params.setMargins(
                0, dp(10), 0, dp(6));

        screen.addView(button, params);

        button.setOnClickListener(
                v -> action.run());
    }

    // REUSABLE HEADING

    private void addHeading(String text) {

        TextView heading = new TextView(this);

        heading.setText(text);

        heading.setTextSize(24);

        heading.setTextColor(SAGE);

        heading.setTypeface(null, Typeface.BOLD);

        heading.setPadding(
                0, dp(18), 0, dp(8));

        screen.addView(heading);
    }

    // REUSABLE DESCRIPTION

    private void addDescription(String text) {

        TextView description = new TextView(this);

        description.setText(text);

        description.setTextSize(16);

        description.setTextColor(MUTED_SAGE);

        description.setPadding(
                0, dp(6), 0, dp(14));

        screen.addView(description);
    }

    // MODERN BACK NAVIGATION

    private void navigateBack() {

        switch (currentPage) {

            case "Levels":
                showHome();
                break;

            case "Mediums":
                showPaintingLevels();
                break;

            case "Studio":
                showPaintMediums();
                break;

            case "Lessons":
            case "Theory":
            case "Mixing":
                showStudio();
                break;

            default:
                finish();
        }
    }

    // SYSTEM BAR SPACING

    private void applyInsets(View view) {

        ViewCompat.setOnApplyWindowInsetsListener(
                view, (v, insets) -> {

                    androidx.core.graphics.Insets bars =
                            insets.getInsets(
                                    WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom);

                    return insets;
                });

        ViewCompat.requestApplyInsets(view);
    }

    // CONVERT DP TO PIXELS

    private int dp(int value) {

        return Math.round(value *
                getResources().getDisplayMetrics().density);
    }
}