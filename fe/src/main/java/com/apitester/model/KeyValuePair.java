package com.apitester.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class KeyValuePair {
    private final StringProperty key = new SimpleStringProperty("");
    private final StringProperty value = new SimpleStringProperty("");

    public KeyValuePair() {}

    public KeyValuePair(String key, String value) {
        this.key.set(key);
        this.value.set(value);
    }

    public StringProperty keyProperty() { return key; }
    public StringProperty valueProperty() { return value; }

    public String getKey() { return key.get(); }
    public void setKey(String key) { this.key.set(key); }

    public String getValue() { return value.get(); }
    public void setValue(String value) { this.value.set(value); }
}
