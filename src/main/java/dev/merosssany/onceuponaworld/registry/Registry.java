package dev.merosssany.onceuponaworld.registry;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public abstract class Registry<K, V> {
    protected Map<K, V> entries;
    
    protected Registry(Map<K, V> map) {
        entries = map;
    }
    
    public Registry() {
        entries = new HashMap<>();
    }
    
    public void register(K key, V value) {
        if (containsKey(key)) return;
        if (containsValue(value)) return;
        entries.put(key, value);
    }
    
    public Set<K> keySet() {
        return entries.keySet();
    }
    
    public Collection<V> values() {
        return entries.values();
    }
    
    public Set<Map.Entry<K, V>> entrySet() {
        return entries.entrySet();
    }
    
    public boolean containsKey(K key) {
        return entries.containsKey(key);
    }
    
    public boolean containsValue(V value) {
        return entries.containsValue(value);
    }
    
    public V get(K key) {
        return entries.get(key);
    }
    
    public boolean isEmpty() {
        return entries.isEmpty();
    }
    
    public <T extends V> T get(Class<T> cls) {
        for (V entry : values()) {
            if (cls.isAssignableFrom(entry.getClass())) {
                return cls.cast(entry);
            }
        }
        return null;
    }
}
