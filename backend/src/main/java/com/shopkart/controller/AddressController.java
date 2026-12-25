package com.shopkart.controller;

import com.shopkart.dto.AddressRequest;
import com.shopkart.entity.Address;
import com.shopkart.entity.User;
import com.shopkart.repository.AddressRepository;
import com.shopkart.util.CurrentUser;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
    private final AddressRepository addresses;
    private final CurrentUser current;

    public AddressController(AddressRepository addresses, CurrentUser current) {
        this.addresses = addresses;
        this.current = current;
    }

    @GetMapping
    public List<Address> list() {
        return addresses.findByUserIdOrderByDefaultAddressDescIdDesc(current.get().getId());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Address> create(@Valid @RequestBody AddressRequest r) {
        User u = current.get();
        List<Address> existing = addresses.findByUserIdOrderByDefaultAddressDescIdDesc(u.getId());
        boolean makeDefault = r.defaultAddress() || existing.isEmpty();
        if (makeDefault) {
            clearDefaults(existing);
        }
        Address a = new Address();
        a.setUser(u);
        map(a, r, makeDefault);
        return ResponseEntity.status(HttpStatus.CREATED).body(addresses.save(a));
    }

    @PutMapping("/{id}")
    @Transactional
    public Address update(@PathVariable Long id, @Valid @RequestBody AddressRequest r) {
        User u = current.get();
        Address a = addresses.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new NoSuchElementException("Address not found"));
        if (r.defaultAddress()) {
            clearDefaults(addresses.findByUserIdOrderByDefaultAddressDescIdDesc(u.getId()));
        }
        map(a, r, r.defaultAddress());
        return addresses.save(a);
    }

    @PatchMapping("/{id}/default")
    @Transactional
    public Address setDefault(@PathVariable Long id) {
        User u = current.get();
        Address target = addresses.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new NoSuchElementException("Address not found"));
        clearDefaults(addresses.findByUserIdOrderByDefaultAddressDescIdDesc(u.getId()));
        target.setDefaultAddress(true);
        return addresses.save(target);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id) {
        User u = current.get();
        Address target = addresses.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new NoSuchElementException("Address not found"));
        boolean wasDefault = target.isDefaultAddress();
        addresses.delete(target);
        if (wasDefault) {
            List<Address> remaining = addresses.findByUserIdOrderByDefaultAddressDescIdDesc(u.getId());
            if (!remaining.isEmpty()) {
                remaining.get(0).setDefaultAddress(true);
                addresses.save(remaining.get(0));
            }
        }
        return ResponseEntity.noContent().build();
    }

    private void clearDefaults(List<Address> list) {
        for (Address item : list) {
            if (item.isDefaultAddress()) {
                item.setDefaultAddress(false);
                addresses.save(item);
            }
        }
    }

    private void map(Address a, AddressRequest r, boolean isDefault) {
        a.setLabel(r.label().trim());
        a.setFullName(r.fullName().trim());
        a.setPhone(r.phone().trim());
        a.setStreet(r.street().trim());
        a.setCity(r.city().trim());
        a.setState(r.state().trim());
        a.setPostalCode(r.postalCode().trim());
        a.setCountry(r.country() != null && !r.country().isBlank() ? r.country().trim() : "India");
        a.setDefaultAddress(isDefault);
    }
}
