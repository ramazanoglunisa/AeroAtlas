
package com.aeroatlas.controller;

import com.aeroatlas.entity.*;
import com.aeroatlas.service.*;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class ManagementController {

    private final ManufacturerService manufacturers;
    private final CountryService countries;
    private final AircraftCategoryService categories;
    private final OperatorService operators;
    private final AircraftOperatorService aircraftOperators;
    private final AircraftService aircraft;
    private final AppUserService users;
    private final OperationLogService logs;

    public ManagementController(
            ManufacturerService manufacturers,
            CountryService countries,
            AircraftCategoryService categories,
            OperatorService operators,
            AircraftOperatorService aircraftOperators,
            AircraftService aircraft,
            AppUserService users,
            OperationLogService logs) {

        this.manufacturers = manufacturers;
        this.countries = countries;
        this.categories = categories;
        this.operators = operators;
        this.aircraftOperators = aircraftOperators;
        this.aircraft = aircraft;
        this.users = users;
        this.logs = logs;
    }

    @GetMapping("/management/{module}")
    public String list(
            @PathVariable String module,
            Model model,
            Authentication auth) {

        if (!Set.of(
                "manufacturers", "countries", "categories",
                "operators", "aircraft-operators",
                "users", "operation-logs"
        ).contains(module)) {
            return "redirect:/";
        }

        if ((module.equals("users") || module.equals("operation-logs"))
                && !isAdmin(auth)) {
            return "redirect:/";
        }

        model.addAttribute("module", module);
        model.addAttribute("moduleTitle", title(module));
        model.addAttribute("isAdmin", isAdmin(auth));

        List<Map<String, Object>> rows = new ArrayList<>();
        List<String> headers = new ArrayList<>();

        switch (module) {

            case "manufacturers" -> {
                headers.addAll(List.of("Üretici", "Ülke", "Kuruluş yılı", "Açıklama"));

                for (Manufacturer x : manufacturers.getAllManufacturers()) {
                    rows.add(row(
                            x.getManufacturerId(),
                            x.getName(),
                            x.getCountry() == null ? "—" : x.getCountry().getName(),
                            x.getFoundedYear(),
                            x.getDescription()
                    ));
                }
            }

            case "countries" -> {
                headers.addAll(List.of("Ülke", "Ülke kodu"));

                for (Country x : countries.getAllCountries()) {
                    rows.add(row(
                            x.getCountryId(),
                            x.getName(),
                            x.getCountryCode()
                    ));
                }
            }

            case "categories" -> {
                headers.addAll(List.of("Kategori", "Tür", "Açıklama"));

                for (AircraftCategory x : categories.getAllCategories()) {
                    rows.add(row(
                            x.getCategoryId(),
                            x.getCategoryName(),
                            x.getAircraftType(),
                            x.getDescription()
                    ));
                }
            }

            case "operators" -> {
                headers.addAll(List.of("Operatör", "Tür", "Ülke", "Açıklama"));

                for (Operator x : operators.getAllOperators()) {
                    rows.add(row(
                            x.getOperatorId(),
                            x.getOperatorName(),
                            x.getOperatorType(),
                            x.getCountry() == null ? "—" : x.getCountry().getName(),
                            x.getDescription()
                    ));
                }
            }

            case "aircraft-operators" -> {
                headers.addAll(List.of(
                        "Uçak", "Operatör", "Başlangıç", "Bitiş", "Notlar"
                ));

                for (AircraftOperator x : aircraftOperators.getAllAircraftOperators()) {
                    rows.add(row(
                            x.getAircraftOperatorId(),
                            x.getAircraft() == null ? "—" : x.getAircraft().getModelName(),
                            x.getOperator() == null ? "—" : x.getOperator().getOperatorName(),
                            x.getStartYear(),
                            x.getEndYear(),
                            x.getNotes()
                    ));
                }
            }

            case "users" -> {
                headers.addAll(List.of(
                        "Kullanıcı adı", "Ad soyad", "E-posta", "Rol", "Durum"
                ));

                for (AppUser x : users.getAllUsers()) {
                    rows.add(row(
                            x.getUserId(),
                            x.getUsername(),
                            x.getFullName(),
                            x.getEmail(),
                            x.getRole(),
                            Boolean.TRUE.equals(x.getIsActive()) ? "Aktif" : "Pasif"
                    ));
                }
            }

            case "operation-logs" -> {
                headers.addAll(List.of(
                        "Tablo", "İşlem", "Kayıt no", "Tarih", "Detay"
                ));

                for (OperationLog x : logs.getAllLogs()) {
                    rows.add(row(
                            x.getLogId(),
                            x.getTableName(),
                            x.getOperationType(),
                            x.getRecordId(),
                            x.getOperationTime(),
                            x.getDetails()
                    ));
                }
            }
        }

        model.addAttribute("headers", headers);
        model.addAttribute("rows", rows);
        model.addAttribute(
                "canEdit",
                isAdmin(auth) && !module.equals("operation-logs")
        );

        return "module-list";
    }

    @GetMapping("/admin/management/{module}/new")
    public String createForm(
            @PathVariable String module,
            Model model) {

        return form(module, null, model);
    }

    @GetMapping("/admin/management/{module}/edit/{id}")
    public String editForm(
            @PathVariable String module,
            @PathVariable Integer id,
            Model model) {

        return form(module, id, model);
    }

    private String form(String module, Integer id, Model model) {

        if (!Set.of(
                "manufacturers", "countries", "categories",
                "operators", "aircraft-operators", "users"
        ).contains(module)) {
            return "redirect:/";
        }

        Map<String, String> values = new HashMap<>();

        if (id != null) {
            switch (module) {

                case "manufacturers" ->
                        manufacturers.getManufacturerById(id).ifPresent(x -> {
                            values.put("name", x.getName());
                            values.put("countryId", str(
                                    x.getCountry() == null ? null : x.getCountry().getCountryId()
                            ));
                            values.put("foundedYear", str(x.getFoundedYear()));
                            values.put("description", x.getDescription());
                        });

                case "countries" ->
                        countries.getCountryById(id).ifPresent(x -> {
                            values.put("name", x.getName());
                            values.put("countryCode", x.getCountryCode());
                        });

                case "categories" ->
                        categories.getCategoryById(id).ifPresent(x -> {
                            values.put("categoryName", x.getCategoryName());
                            values.put("aircraftType", x.getAircraftType());
                            values.put("description", x.getDescription());
                        });

                case "operators" ->
                        operators.getOperatorById(id).ifPresent(x -> {
                            values.put("operatorName", x.getOperatorName());
                            values.put("operatorType", x.getOperatorType());
                            values.put("countryId", str(
                                    x.getCountry() == null ? null : x.getCountry().getCountryId()
                            ));
                            values.put("description", x.getDescription());
                        });

                case "aircraft-operators" ->
                        aircraftOperators.getAircraftOperatorById(id).ifPresent(x -> {
                            values.put("aircraftId", str(
                                    x.getAircraft() == null ? null : x.getAircraft().getAircraftId()
                            ));
                            values.put("operatorId", str(
                                    x.getOperator() == null ? null : x.getOperator().getOperatorId()
                            ));
                            values.put("startYear", str(x.getStartYear()));
                            values.put("endYear", str(x.getEndYear()));
                            values.put("notes", x.getNotes());
                        });

                case "users" ->
                        users.getUserById(id).ifPresent(x -> {
                            values.put("username", x.getUsername());
                            values.put("fullName", x.getFullName());
                            values.put("email", x.getEmail());
                            values.put("role", x.getRole());
                            values.put("isActive", str(x.getIsActive()));
                        });
            }
        }

        model.addAttribute("module", module);
        model.addAttribute("moduleTitle", title(module));
        model.addAttribute("recordId", id);

        List<Map<String, Object>> fields = new ArrayList<>();

        switch (module) {

            case "manufacturers" -> {
                fields.add(field("name", "Üretici adı", values.get("name"), "text"));
                fields.add(select(
                        "countryId",
                        "Ülke",
                        values.get("countryId"),
                        countries.getAllCountries().stream()
                                .map(x -> opt(x.getCountryId(), x.getName()))
                                .toList()
                ));
                fields.add(field("foundedYear", "Kuruluş yılı", values.get("foundedYear"), "number"));
                fields.add(field("description", "Açıklama", values.get("description"), "textarea"));
            }

            case "countries" -> {
                fields.add(field("name", "Ülke adı", values.get("name"), "text"));
                fields.add(field("countryCode", "Ülke kodu (2 harf)", values.get("countryCode"), "text"));
            }

            case "categories" -> {
                fields.add(field("categoryName", "Kategori adı", values.get("categoryName"), "text"));
                fields.add(field(
                        "aircraftType",
                        "Uçak türü (CIVIL / MILITARY)",
                        values.get("aircraftType"),
                        "text"
                ));
                fields.add(field("description", "Açıklama", values.get("description"), "textarea"));
            }

            case "operators" -> {
                fields.add(field("operatorName", "Operatör adı", values.get("operatorName"), "text"));
                fields.add(select(
                        "operatorType",
                        "Operatör türü",
                        values.getOrDefault("operatorType", "OTHER"),
                        List.of(
                                opt("AIRLINE", "Hava Yolu Şirketi"),
                                opt("AIR_FORCE", "Hava Kuvvetleri"),
                                opt("GOVERNMENT", "Devlet Kurumu"),
                                opt("OTHER", "Diğer")
                        )
                ));
                fields.add(select(
                        "countryId",
                        "Ülke",
                        values.get("countryId"),
                        countries.getAllCountries().stream()
                                .map(x -> opt(x.getCountryId(), x.getName()))
                                .toList()
                ));
                fields.add(field("description", "Açıklama", values.get("description"), "textarea"));
            }

            case "aircraft-operators" -> {
                fields.add(select(
                        "aircraftId",
                        "Uçak",
                        values.get("aircraftId"),
                        aircraft.getAllAircraft().stream()
                                .map(x -> opt(x.getAircraftId(), x.getModelName()))
                                .toList()
                ));
                fields.add(select(
                        "operatorId",
                        "Operatör",
                        values.get("operatorId"),
                        operators.getAllOperators().stream()
                                .map(x -> opt(x.getOperatorId(), x.getOperatorName()))
                                .toList()
                ));
                fields.add(field("startYear", "Başlangıç yılı", values.get("startYear"), "number"));
                fields.add(field("endYear", "Bitiş yılı", values.get("endYear"), "number"));
                fields.add(field("notes", "Notlar", values.get("notes"), "textarea"));
            }

            case "users" -> {
                fields.add(field("username", "Kullanıcı adı", values.get("username"), "text"));
                fields.add(field("fullName", "Ad soyad", values.get("fullName"), "text"));
                fields.add(field("email", "E-posta", values.get("email"), "email"));
                fields.add(field("password", "Şifre (düzenlemede boş bırakılabilir)", null, "password"));
                fields.add(field(
                        "role",
                        "Rol (ADMIN / USER)",
                        values.getOrDefault("role", "USER"),
                        "text"
                ));
                fields.add(field(
                        "isActive",
                        "Aktif mi? (true / false)",
                        values.getOrDefault("isActive", "true"),
                        "text"
                ));
            }
        }

        model.addAttribute("fields", fields);
        return "module-form";
    }

    @PostMapping("/admin/management/{module}/save")
    public String save(
            @PathVariable String module,
            @RequestParam Map<String, String> p,
            RedirectAttributes flash) {

        Integer id = num(p.get("recordId"));

        if (!Set.of(
                "manufacturers", "countries", "categories",
                "operators", "aircraft-operators", "users"
        ).contains(module)) {
            flash.addFlashAttribute("errorMessage", "Geçersiz yönetim modülü.");
            return "redirect:/";
        }

        switch (module) {

            case "manufacturers" -> {
                Manufacturer x = id == null
                        ? new Manufacturer()
                        : manufacturers.getManufacturerById(id).orElseThrow();

                x.setName(p.get("name"));
                x.setCountry(countries.getCountryById(num(p.get("countryId"))).orElse(null));
                x.setFoundedYear(shortNum(p.get("foundedYear")));
                x.setDescription(p.get("description"));

                manufacturers.saveManufacturer(x);
            }

            case "countries" -> {
                Country x = id == null
                        ? new Country()
                        : countries.getCountryById(id).orElseThrow();

                x.setName(p.get("name"));
                x.setCountryCode(blankNull(p.get("countryCode")));

                countries.saveCountry(x);
            }

            case "categories" -> {
                AircraftCategory x = id == null
                        ? new AircraftCategory()
                        : categories.getCategoryById(id).orElseThrow();

                String aircraftType = required(p.get("aircraftType"), "Uçak türü")
                        .toUpperCase(Locale.ROOT);

                if (!Set.of("CIVIL", "MILITARY").contains(aircraftType)) {
                    throw new IllegalArgumentException("Uçak türü CIVIL veya MILITARY olmalıdır.");
                }

                x.setCategoryName(p.get("categoryName"));
                x.setAircraftType(aircraftType);
                x.setDescription(p.get("description"));

                categories.saveCategory(x);
            }

            case "operators" -> {
                Operator x = id == null
                        ? new Operator()
                        : operators.getOperatorById(id).orElseThrow();

                x.setOperatorName(p.get("operatorName"));
                String operatorType = required(p.get("operatorType"), "Operatör türü")
                        .toUpperCase(Locale.ROOT);

                if (!Set.of("AIRLINE", "AIR_FORCE", "GOVERNMENT", "OTHER")
                        .contains(operatorType)) {
                    throw new IllegalArgumentException("Geçersiz operatör türü.");
                }

                x.setOperatorType(operatorType);
                x.setCountry(countries.getCountryById(num(p.get("countryId"))).orElse(null));
                x.setDescription(p.get("description"));

                operators.saveOperator(x);
            }

            case "aircraft-operators" -> {
                AircraftOperator x = id == null
                        ? new AircraftOperator()
                        : aircraftOperators.getAircraftOperatorById(id).orElseThrow();

                x.setAircraft(
                        aircraft.getAircraftById(num(p.get("aircraftId"))).orElseThrow()
                );
                x.setOperator(
                        operators.getOperatorById(num(p.get("operatorId"))).orElseThrow()
                );
                x.setStartYear(shortNum(p.get("startYear")));
                x.setEndYear(shortNum(p.get("endYear")));
                x.setNotes(p.get("notes"));

                aircraftOperators.saveAircraftOperator(x);
            }

            case "users" -> {
                AppUser x = id == null
                        ? new AppUser()
                        : users.getUserById(id).orElseThrow();

                x.setUsername(required(p.get("username"), "Kullanıcı adı"));
                x.setFullName(required(p.get("fullName"), "Ad soyad"));
                x.setEmail(required(p.get("email"), "E-posta"));

                String role = required(p.get("role"), "Rol")
                        .toUpperCase(Locale.ROOT);

                if (!role.equals("ADMIN") && !role.equals("USER")) {
                    throw new IllegalArgumentException("Rol ADMIN veya USER olmalıdır.");
                }

                x.setRole(role);

                String activeValue = required(p.get("isActive"), "Kullanıcı durumu");

                if (!activeValue.equalsIgnoreCase("true")
                        && !activeValue.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Kullanıcı durumu geçersiz.");
                }

                x.setIsActive(Boolean.parseBoolean(activeValue));

                String password = p.get("password");

                users.saveUser(x, password);
            }

            default -> {
                return "redirect:/";
            }
        }

        flash.addFlashAttribute("successMessage", "Kayıt başarıyla kaydedildi.");
        return "redirect:/management/" + module;
    }

    @PostMapping("/admin/management/{module}/delete/{id}")
    public String delete(
            @PathVariable String module,
            @PathVariable Integer id,
            RedirectAttributes flash) {

        if (!Set.of(
                "manufacturers", "countries", "categories",
                "operators", "aircraft-operators", "users"
        ).contains(module)) {
            flash.addFlashAttribute("errorMessage", "Geçersiz yönetim modülü.");
            return "redirect:/";
        }

        switch (module) {
            case "manufacturers" -> manufacturers.deleteManufacturer(id);
            case "countries" -> countries.deleteCountry(id);
            case "categories" -> categories.deleteCategory(id);
            case "operators" -> operators.deleteOperator(id);
            case "aircraft-operators" -> aircraftOperators.deleteAircraftOperator(id);
            case "users" -> users.deleteUser(id);
            default -> {
                return "redirect:/";
            }
        }

        flash.addFlashAttribute("successMessage", "Kayıt silindi.");
        return "redirect:/management/" + module;
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    }

    private String title(String module) {
        return switch (module) {
            case "manufacturers" -> "Üretici Yönetimi";
            case "countries" -> "Ülke Yönetimi";
            case "categories" -> "Kategori Yönetimi";
            case "operators" -> "Operatör Yönetimi";
            case "aircraft-operators" -> "Uçak–Operatör Eşleştirmeleri";
            case "users" -> "Kullanıcı Yönetimi";
            case "operation-logs" -> "İşlem Kayıtları";
            default -> "Yönetim";
        };
    }

    private Map<String, Object> row(Object id, Object... values) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("values", Arrays.asList(values));
        return map;
    }

    private Map<String, Object> field(
            String name,
            String label,
            String value,
            String type) {

        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("label", label);
        map.put("value", value);
        map.put("type", type);
        return map;
    }

    private Map<String, Object> select(
            String name,
            String label,
            String value,
            List<Map<String, Object>> options) {

        Map<String, Object> map = field(name, label, value, "select");
        map.put("options", options);
        return map;
    }

    private Map<String, Object> opt(Object id, String label) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("label", label);
        return map;
    }

    private Integer num(String value) {
        return value == null || value.isBlank()
                ? null
                : Integer.valueOf(value);
    }

    private Short shortNum(String value) {
        return value == null || value.isBlank()
                ? null
                : Short.valueOf(value);
    }

    private String str(Object value) {
        return value == null ? "" : value.toString();
    }

    private String blankNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " boş bırakılamaz.");
        }

        return value.trim();
    }
}
