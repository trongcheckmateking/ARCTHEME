package vn.luuly.arcwidgets;

import android.media.AudioDeviceInfo;

final class AudioReading {
    private AudioReading() {}
    // Only public audio device types; never infer that an A2DP device is earbuds.
    static int classify(int type) {
        switch (type) {
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:
            case AudioDeviceInfo.TYPE_BLE_SPEAKER:
            case AudioDeviceInfo.TYPE_BLE_BROADCAST:
            case AudioDeviceInfo.TYPE_HEARING_AID:
                return 1;
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
            case AudioDeviceInfo.TYPE_USB_HEADSET:
                return 2;
            default: return 0;
        }
    }

    static String label(int mask) {
        if (mask == 3) return "Bluetooth + có dây";
        if (mask == 1) return "Bluetooth audio";
        if (mask == 2) return "Tai nghe có dây";
        if (mask == 0) return "Chưa thấy kết nối";
        return "Không đọc được";
    }
}
