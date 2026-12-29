package com.jbntech.automatu.util;

import android.content.Context;
import android.net.Uri;
import com.jbntech.automatu.dto.UssdExcelCodesDto;
import com.jbntech.automatu.exceptions.HeaderNotFoundException;
import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/* JADX INFO: loaded from: classes3.dex */
public class ReadCsvFile {
    private static final String[] expectedHeaders = {"ussd_name", "ussd_desc", "ussd_options", "ussd_code"};

    public static List<UssdExcelCodesDto> readCSVData(Context context, Uri uri) throws CsvValidationException, IOException, HeaderNotFoundException {
        ArrayList arrayList = new ArrayList();
        for (Map<String, String> map : readCSVDataWithHeaderAware(context, uri)) {
            String str = map.get("ussd_name");
            String str2 = map.get("ussd_desc");
            String str3 = map.get("ussd_code");
            String str4 = map.get("ussd_options");
            UssdExcelCodesDto ussdExcelCodesDto = new UssdExcelCodesDto();
            ussdExcelCodesDto.setUssdName(str);
            ussdExcelCodesDto.setUssdDescription(str2);
            ussdExcelCodesDto.setUssdShortCode(str3);
            ussdExcelCodesDto.setUssdOptions(str4);
            arrayList.add(ussdExcelCodesDto);
        }
        return arrayList;
    }

    private static List<Map<String, String>> readCSVDataWithHeaderAware(Context context, Uri uri) throws CsvValidationException, IOException, HeaderNotFoundException {
        ArrayList arrayList = new ArrayList();
        InputStream inputStreamOpenInputStream = context.getContentResolver().openInputStream(uri);
        if (inputStreamOpenInputStream == null) {
            return new ArrayList();
        }
        CSVReaderHeaderAware cSVReaderHeaderAware = new CSVReaderHeaderAware(new InputStreamReader(inputStreamOpenInputStream));
        while (true) {
            Map<String, String> map = cSVReaderHeaderAware.readMap();
            if (map == null) {
                return arrayList;
            }
            Map<String, String> mapTrimHeaders = trimHeaders(map);
            arrayList.add(mapTrimHeaders);
            if (arrayList.size() == 1) {
                checkHeaderExists(mapTrimHeaders.keySet());
            }
        }
    }

    private static Map<String, String> trimHeaders(Map<String, String> data) {
        final HashMap map = new HashMap();
        data.forEach(new BiConsumer() { // from class: com.jbntech.automatu.util.ReadCsvFile$$ExternalSyntheticLambda0
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                map.put(((String) obj).trim(), (String) obj2);
            }
        });
        return map;
    }

    private static boolean checkHeaderExists(Set<String> headerSet) throws HeaderNotFoundException {
        for (String str : expectedHeaders) {
            if (!headerSet.contains(str)) {
                throw new HeaderNotFoundException("Header '" + str + "' is not present in CSV file ");
            }
        }
        return true;
    }
}
