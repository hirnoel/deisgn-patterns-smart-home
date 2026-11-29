package com.smarthome.factories;

import com.smarthome.adapters.BlindsAdapter;
import com.smarthome.core.SmartDevice;
import com.smarthome.devices.SmartAC;
import com.smarthome.devices.SmartLight;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeviceFactoryTest {

    @Test
    void createsSmartLight() {
        SmartDevice device = DeviceFactory.createDevice("light", "Lamp", "Bedroom");
        assertInstanceOf(SmartLight.class, device);
        assertEquals("Lamp", device.getName());
        assertEquals("Bedroom", device.getLocation());
    }

    @Test
    void createsSmartACCaseInsensitive() {
        SmartDevice device = DeviceFactory.createDevice("AC", "Cooler", "Living Room");
        assertInstanceOf(SmartAC.class, device);
        assertEquals("Cooler", device.getName());
        assertEquals("Living Room", device.getLocation());
    }

    @Test
    void createsBlindsAdapter() {
        SmartDevice device = DeviceFactory.createDevice("blinds", "Shades", "Kitchen");
        assertInstanceOf(BlindsAdapter.class, device);
        assertEquals("Shades", device.getName());
        assertEquals("Kitchen", device.getLocation());
    }

    @Test
    void throwsExceptionForUnknownDeviceType() {
        assertThrows(IllegalArgumentException.class, () ->
                DeviceFactory.createDevice("toaster", "My Toaster", "Kitchen")
        );
    }
}
