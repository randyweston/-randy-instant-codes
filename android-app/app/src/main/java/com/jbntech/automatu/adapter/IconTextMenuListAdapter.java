package com.jbntech.automatu.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.dto.IconMenuDto;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class IconTextMenuListAdapter extends BaseAdapter {
    private final List<IconMenuDto> iconMenuItems;
    private final LayoutInflater layoutInflater;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public IconTextMenuListAdapter(Context activity, List<IconMenuDto> iconMenuItems) {
        this.iconMenuItems = iconMenuItems;
        this.layoutInflater = (LayoutInflater) activity.getSystemService("layout_inflater");
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.iconMenuItems.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.iconMenuItems.get(i);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = this.layoutInflater.inflate(R.layout.layout_single_ussd_menu, (ViewGroup) null);
        }
        ImageView imageView = (ImageView) view.findViewById(R.id.ivMenuIcon);
        TextView textView = (TextView) view.findViewById(R.id.tvMenuName);
        IconMenuDto iconMenuDto = this.iconMenuItems.get(i);
        imageView.setImageDrawable(iconMenuDto.getIcon());
        textView.setText(iconMenuDto.getMenuText());
        return view;
    }
}
