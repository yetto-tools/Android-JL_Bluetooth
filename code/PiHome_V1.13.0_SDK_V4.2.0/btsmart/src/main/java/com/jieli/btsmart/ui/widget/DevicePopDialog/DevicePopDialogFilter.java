package com.jieli.btsmart.ui.widget.DevicePopDialog;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.impl.rcsp.RCSPController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : chensenhua
 * @e-mail : chensenhua@zh-jieli.com
 * @date : 2020/11/5 3:16 PM
 * @desc : Filter manager class
 */
public class DevicePopDialogFilter {
    private static DevicePopDialogFilter instance;
    private final List<BleScanMessage> list = new ArrayList<>();
    private final List<IgnoreFilter> ignoreFilters = new ArrayList<>();
    /**
     * Ignored device list
     */
    private final List<String> ignoreDeviceList = new ArrayList<>();

    public static DevicePopDialogFilter getInstance() {
        if (instance == null) {
            instance = new DevicePopDialogFilter();
        }
        return instance;
    }


    public void addIgnoreFilter(IgnoreFilter filter) {
        ignoreFilters.add(filter);
    }

    public void removeIgnoreFilter(IgnoreFilter filter) {
        ignoreFilters.remove(filter);
    }

    boolean shouldIgnore(BleScanMessage bleScanMessage) {
        for (IgnoreFilter filter : ignoreFilters) {
            if (filter.shouldIgnore(bleScanMessage)) {
                return true;
            }
        }
        return filterBySeq(bleScanMessage);
    }

    void addSeqIgnore(BleScanMessage scanMessage) {
        list.add(0, scanMessage);
    }

    public boolean isIgnoreDevice(RCSPController controller, String address) {
        if (ignoreDeviceList.isEmpty()) return false;
        boolean ret = ignoreDeviceList.contains(address);
        if (!ret) {
            String mappedAddress = controller.getMappedDeviceAddress(address);
            if (null == mappedAddress) return false;
            ret = ignoreDeviceList.contains(mappedAddress);
        }
        return ret;
    }

    public void addIgnoreDevice(String address) {
        if (null != address && !ignoreDeviceList.contains(address)) {
            ignoreDeviceList.add(address);
        }
    }

    public void removeIgnoreDevice(RCSPController controller, String address) {
        if (null == address) return;
        if (!ignoreDeviceList.remove(address)) {
            String mappedAddress = controller.getMappedDeviceAddress(address);
            ignoreDeviceList.remove(mappedAddress);
        }
    }

    private boolean filterBySeq(BleScanMessage bleScanMessage) {
        BleScanMessage tmp = null;
        for (BleScanMessage message : list) {
            if (message.baseEquals(bleScanMessage)) {
                tmp = message;
                break;
            }
        }
        //Determine whether to filter by seq; other rules can be added here
        if (tmp != null && bleScanMessage.getSeq() == tmp.getSeq()) {
            return true;
        } else {
            list.remove(tmp);//Clear the cache of expired advertising info
        }
        return false;
    }


    public interface IgnoreFilter {
        boolean shouldIgnore(BleScanMessage bleScanMessage);
    }
}
