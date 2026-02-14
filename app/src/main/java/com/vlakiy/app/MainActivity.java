package com.vlakiy.app;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.vlakiy.app.UI.ScheduleViewModel;
import com.vlakiy.app.UI.ScheduleViewModelFactory;
import com.vlakiy.app.core.Connector;
import com.vlakiy.app.core.DownloaderFromUrl;
import com.vlakiy.app.core.Schedule;
import com.vlakiy.app.core.ScheduleData;
import com.vlakiy.app.core.ScheduleEntities.ScheduleLesson;
import com.vlakiy.app.core.ScheduleExcelParser;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends AppCompatActivity {

    private static final Logger log = LogManager.getLogger(MainActivity.class);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    boolean isSplashScreenActive = true;

    private ScheduleViewModel viewModel;

    private LinearLayout lessonsLayout;
    private LayoutInflater inflater;
    private TextView text;
    private TextView groupNameText;
    private TextView dayOfWeekText;
    private Spinner groupsSpinner;
    private Spinner daysOfWeekSpinner;
    private Button tryLoadScheduleButton;
    private ImageView loadingImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        splashScreen.setKeepOnScreenCondition(() -> isSplashScreenActive);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        text.setText("Выберите группу и день, а затем нажмите на кнопку!");

        executor.execute(() -> {
            try {
                URL scheduleFileUrl = new URL(Schedule.SCHEDULE_URL_FROM_DOWNLOAD);
                Schedule schedule = getSchedule(scheduleFileUrl);
                AtomicBoolean isScheduleLoaded = new AtomicBoolean(schedule.tryLoadGroups());

                if (isScheduleLoaded.get()) {
                    log.error(Arrays.toString(schedule.getGroupNames()));
                }

                handler.post(() -> {
                    viewModel = new ViewModelProvider(this, new ScheduleViewModelFactory(schedule)).get(ScheduleViewModel.class);
                    setupInitialUI(isScheduleLoaded, schedule);
                    setupObservers();
                    setupSpinnerListeners();
                    isSplashScreenActive = false;
                });

            } catch (MalformedURLException e) {
                log.error("Неверный URL!", e);
                handler.post(() -> {
                    isSplashScreenActive = false;
                    text.setText("Не удалось загрузить расписание :(\nНеверный URL расписания!");
                });
            }
        });
    }

    private void initViews() {
        lessonsLayout = findViewById(R.id.lessonsLayout);
        inflater = LayoutInflater.from(this);
        text = findViewById(R.id.randomText);
        groupNameText = findViewById(R.id.groupNameText);
        dayOfWeekText = findViewById(R.id.dayOfWeekText);
        groupsSpinner = findViewById(R.id.groupsSpinner);
        daysOfWeekSpinner = findViewById(R.id.daysOfWeekSpinner);
        tryLoadScheduleButton = findViewById(R.id.tryLoadScheduleButton);
        loadingImage = findViewById(R.id.loadingImage);
    }

    private void setupInitialUI(AtomicBoolean isScheduleLoaded, Schedule schedule) {
        if (!isScheduleLoaded.get()) {
            text.setText("Не удалось загрузить расписание :(\nПопробуйте подключиться к интернету и перезапустить приложение!");
            tryLoadScheduleButton.setVisibility(VISIBLE);

            tryLoadScheduleButton.setOnClickListener(v -> {
                loadingImage.setVisibility(VISIBLE);
                ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(loadingImage, "rotation", 0f, 360f);
                rotationAnimator.setDuration(2000);
                rotationAnimator.setInterpolator(new LinearInterpolator());
                rotationAnimator.setRepeatCount(ObjectAnimator.INFINITE);
                rotationAnimator.start();

                tryLoadScheduleButton.setVisibility(GONE);

                executor.execute(() -> {
                    isScheduleLoaded.set(schedule.tryLoadGroups());

                    handler.post(() -> {
                        loadingImage.setVisibility(GONE);
                        if (isScheduleLoaded.get()) {
                            viewModel.updateGroupNames();
                            viewModel.updateDaysOfWeek();
                        } else {
                            tryLoadScheduleButton.setVisibility(VISIBLE);
                        }
                    });
                });
            });

        } else {
            viewModel.updateGroupNames();
            viewModel.updateDaysOfWeek();
        }
    }

    private void setupObservers() {
        viewModel.getGroupNames().observe(this, groupNames -> {
            ArrayAdapter<String> groupsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, groupNames);
            groupsSpinner.setAdapter(groupsAdapter);
            groupsSpinner.setVisibility(VISIBLE);
            daysOfWeekSpinner.setVisibility(VISIBLE);
        });

        viewModel.getDaysOfWeek().observe(this, daysOfWeek -> {
            ArrayAdapter<String> daysOfWeekAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, daysOfWeek);
            daysOfWeekSpinner.setAdapter(daysOfWeekAdapter);
        });

        viewModel.getLessons().observe(this, lessons -> {
            groupNameText.setText(viewModel.getSelectedGroupName().getValue());
            dayOfWeekText.setText(viewModel.getSelectedDayOfWeek().getValue());
            addLessonsUI(lessons);
        });
    }

    private void setupSpinnerListeners() {
        groupsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedGroupName = parent.getSelectedItem().toString();
                viewModel.setSelectedGroupName(selectedGroupName);

                String selectedDayOfWeek = viewModel.getSelectedDayOfWeek().getValue();
                if (selectedDayOfWeek == null)
                    selectedDayOfWeek = daysOfWeekSpinner.getSelectedItem().toString();

                viewModel.loadLessons(selectedGroupName, selectedDayOfWeek);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        daysOfWeekSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDayOfWeek = parent.getSelectedItem().toString();
                viewModel.setSelectedDayOfWeek(selectedDayOfWeek);

                String selectedGroupName = viewModel.getSelectedGroupName().getValue();
                if (selectedGroupName == null)
                    selectedGroupName = "";

                viewModel.loadLessons(selectedGroupName, selectedDayOfWeek);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @NonNull
    private Schedule getSchedule(URL scheduleFileUrl) {
        DownloaderFromUrl downloader = new DownloaderFromUrl(getDataDir().getPath());
        ScheduleData scheduleData = new ScheduleData(downloader.getPathToDownload());
        Connector connector = new Connector(scheduleFileUrl);
        ScheduleExcelParser scheduleParser = new ScheduleExcelParser(downloader.getPathToDownload());
        return new Schedule(downloader, connector, scheduleData, scheduleParser);
    }

    private void addLessonsUI(ScheduleLesson[] lessons) {
        if (lessons == null)
            return;

        lessonsLayout.removeAllViews();

        for (ScheduleLesson lesson : lessons) {
            View lessonView = inflater.inflate(R.layout.wrapped_lesson_layout, lessonsLayout, false);

            TextView lessonNumberText = lessonView.findViewById(R.id.lessonNumberText);
            TextView lessonTimeText = lessonView.findViewById(R.id.lessonTimeText);
            TextView lessonNameText = lessonView.findViewById(R.id.lessonNameText);
            TextView lessonTeacherText = lessonView.findViewById(R.id.lessonTeacherText);
            TextView lessonClassroomText = lessonView.findViewById(R.id.lessonClassroomText);
            TextView lessonClassroomDownText = lessonView.findViewById(R.id.lessonClassroomDownText);
            ImageView lessonDownArrow = lessonView.findViewById(R.id.lessonDownArrow);

            lessonNumberText.setText(lesson.getNumber());
            lessonTimeText.setText(lesson.getTime());
            lessonNameText.setText(lesson.getWrappedNameOfLesson());
            lessonTeacherText.setText(lesson.getTeacherName());
            lessonClassroomText.setText(lesson.getClassRoom());
            lessonClassroomDownText.setText(lesson.getClassRoom());

            boolean isEventLesson = lessonNumberText.getText().toString().isEmpty();
            boolean isLessonEmpty = lessonNameText.getText().toString().isEmpty();
            boolean isTeacherEmpty = lessonTeacherText.getText().toString().isEmpty();

            if (isLessonEmpty) {
                lessonNameText.setVisibility(GONE);
            }

            if (isLessonEmpty || isEventLesson || isTeacherEmpty) {
                lessonDownArrow.setVisibility(INVISIBLE);
            } else {
                lessonView.setOnClickListener(v -> {
                    if (lessonTeacherText.getVisibility() == GONE) {
                        lessonTeacherText.setVisibility(VISIBLE);
                        lessonClassroomText.setVisibility(GONE);
                        lessonClassroomDownText.setVisibility(VISIBLE);
                        lessonNameText.setText(lesson.getNameOfLesson());
                        rotateTo(180f, lessonDownArrow);
                    } else {
                        lessonTeacherText.setVisibility(GONE);
                        lessonClassroomText.setVisibility(VISIBLE);
                        lessonClassroomDownText.setVisibility(GONE);
                        lessonNameText.setText(lesson.getWrappedNameOfLesson());
                        rotateTo(0f, lessonDownArrow);
                    }
                });
            }

            lessonsLayout.addView(lessonView);
        }
    }

    private static void rotateTo(float rotationAngle, ImageView lessonDownArrow) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(lessonDownArrow, "rotation", rotationAngle);
        animator.setDuration(100);
        animator.start();
    }
}
