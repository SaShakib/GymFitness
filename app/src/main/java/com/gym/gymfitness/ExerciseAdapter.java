package com.gym.gymfitness;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import pl.droidsonroids.gif.GifImageView;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private Context context;
    private ArrayList<Exercise> exerciseList;

    public ExerciseAdapter(Context context, ArrayList<Exercise> exerciseList) {
        this.context = context;
        this.exerciseList = exerciseList;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.exercise_list_row, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exerciseList.get(position);
        holder.itemTextView.setText(exercise.getName());
        holder.subItemTextView.setText(exercise.getBodyPart());
        Glide.with(context).asGif().load(exercise.getGifUrl()).into(holder.itemImageView);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, singleExerciseActivity.class);
            intent.putExtra("EXERCISE_ID", exercise.getId());
            Log.d("exerciseList", exercise.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        GifImageView itemImageView;
        TextView itemTextView;
        TextView subItemTextView;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImageView = itemView.findViewById(R.id.itemImageView);
            itemTextView = itemView.findViewById(R.id.itemTextView);
            subItemTextView = itemView.findViewById(R.id.subItemTextView);
        }
    }
}
