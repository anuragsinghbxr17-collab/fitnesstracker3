package com.example.fitnessapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fitnessapp.R;
import com.example.fitnessapp.models.Habit;
import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {
    private List<Habit> habits;
    private OnHabitClickListener listener;

    public interface OnHabitClickListener {
        void onHabitToggle(Habit habit, boolean completed);
        void onHabitEdit(Habit habit);
        void onHabitDelete(Habit habit);
    }

    public HabitAdapter(List<Habit> habits, OnHabitClickListener listener) {
        this.habits = habits;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.habit_item, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.bind(habit, listener);
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    public void updateHabits(List<Habit> newHabits) {
        this.habits = newHabits;
        notifyDataSetChanged();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        private TextView habitName;
        private TextView habitStreak;
        private TextView habitTarget;
        private Button toggleButton;
        private Button editButton;
        private Button deleteButton;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            habitName = itemView.findViewById(R.id.habit_name);
            habitStreak = itemView.findViewById(R.id.habit_streak);
            habitTarget = itemView.findViewById(R.id.habit_target);
            toggleButton = itemView.findViewById(R.id.toggle_button);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }

        public void bind(Habit habit, OnHabitClickListener listener) {
            habitName.setText(habit.getName());
            habitStreak.setText("Streak: " + habit.getCurrentStreak() + " days");
            habitTarget.setText("Target: " + habit.getTargetDays() + " days");

            if (habit.isCompletedToday()) {
                toggleButton.setText("Completed");
                toggleButton.setBackgroundColor(itemView.getContext().getColor(R.color.green));
            } else {
                toggleButton.setText("Mark Complete");
                toggleButton.setBackgroundColor(itemView.getContext().getColor(R.color.blue));
            }

            toggleButton.setOnClickListener(v -> {
                boolean newState = !habit.isCompletedToday();
                listener.onHabitToggle(habit, newState);
            });

            editButton.setOnClickListener(v -> listener.onHabitEdit(habit));
            deleteButton.setOnClickListener(v -> listener.onHabitDelete(habit));
        }
    }
}