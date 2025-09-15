package com.saveetha.physiocure.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.saveetha.physiocure.R;
import com.saveetha.physiocure.model.CalendarDayModel;

import java.util.List;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.ViewHolder> {

    private final List<CalendarDayModel> dateList;
    private final Context context;

    public CalendarAdapter(Context context, List<CalendarDayModel> dateList) {
        this.context = context;
        this.dateList = dateList;
    }

    @NonNull
    @Override
    public CalendarAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarAdapter.ViewHolder holder, int position) {
        CalendarDayModel model = dateList.get(position);
        holder.tvDay.setText(model.getDay());
        holder.tvDate.setText(model.getDate());

        // Set background based on finished or today
        if (model.isFinished()) {
            holder.itemView.setBackgroundResource(R.drawable.bg_calendar_finished);
        } else if (model.isToday()) {
            holder.itemView.setBackgroundResource(R.drawable.bg_calendar_default); // you can also make a special today bg
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_calendar_default);
        }
    }

    @Override
    public int getItemCount() {
        return dateList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay, tvDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDay);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
