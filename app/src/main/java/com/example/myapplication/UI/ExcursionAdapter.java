package com.example.myapplication.UI;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Entities.Excursion;
import com.example.myapplication.Entities.Vacation;
import com.example.myapplication.R;

import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {
    private List<Excursion> mExcursions;
    private final Context context;
    public ExcursionAdapter(Context context){
        mInflater =LayoutInflater.from(context);
        this.context = context;
    }
    private final LayoutInflater mInflater;



    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.excursion_list_item,parent,false);
        return new ExcursionViewHolder(itemView);

    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        if(mExcursions !=null) {
            Excursion current = mExcursions.get(position);
            String name = current.getExcursionName();
            int exID = current.getExcursionID();
            int vacID = current.getVacationID();
            String date = current.getExcursionDate();
            holder.excursionItemView.setText(name);
            holder.excursionItemView2.setText(Integer.toString((exID)));
            holder.excursionItemView3.setText(date);
            holder.excursionItemView4.setText(Integer.toString(vacID));
        }
        else{
            holder.excursionItemView.setText("No excursion name");
            holder.excursionItemView2.setText("No excursion ID");
            holder.excursionItemView3.setText("No excursion date");
            holder.excursionItemView4.setText("No vacation ID");


        }

    }
    public void setExcursions(List<Excursion>excursions){
        mExcursions = excursions;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        if (mExcursions != null) {
            return mExcursions.size();
        } else return 0;
    }

    public class ExcursionViewHolder extends RecyclerView.ViewHolder {

        private final TextView excursionItemView;
        private final TextView excursionItemView2;
        private final TextView excursionItemView3;
        private final TextView excursionItemView4;
        private ExcursionViewHolder(@NonNull View itemView) {
            super(itemView);
            excursionItemView=itemView.findViewById(R.id.textView5);
            excursionItemView2 = itemView.findViewById(R.id.textView6);
            excursionItemView3 =itemView.findViewById(R.id.textView7);
            excursionItemView4 = itemView.findViewById(R.id.textView8);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAbsoluteAdapterPosition();
                    final Excursion current = mExcursions.get(position);
                    Intent intent = new Intent(context, ExcursionDetails.class);
                    intent.putExtra("excursionID", current.getExcursionID());
                    intent.putExtra("excursionName", current.getExcursionName());
                    intent.putExtra("excursionDate", current.getExcursionDate());
                    intent.putExtra("vacationID",current.getVacationID());
                    context.startActivity(intent);
                }
            });
        }


    }

}
