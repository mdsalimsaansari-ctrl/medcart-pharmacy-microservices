/**
 * MedCart Shared Configuration Constants
 */
(function (window) {
    "use strict";

    window.MC_CONFIG = {
        STORAGE_KEYS: {
            TOKEN: "mc_jwt_token",
            USER: "mc_user_profile",
            CART: "mc_shopping_cart"
        },
        LOW_STOCK_THRESHOLD: 20,
        CURRENCY: "$",
        CATEGORIES: [
            { code: "PAIN_AND_FEVER", label: "Pain & Fever", short: "PF" },
            { code: "ANTIBIOTICS_AND_RX", label: "Antibiotics & Rx", short: "Rx" },
            { code: "COLD_AND_ALLERGY", label: "Cold & Allergy", short: "CA" },
            { code: "VITAMINS_AND_SUPPLEMENTS", label: "Vitamins & Immunity", short: "VI" },
            { code: "DIABETES_AND_HEART", label: "Diabetes & Cardiac", short: "DC" },
            { code: "FIRST_AID_AND_DEVICES", label: "First Aid & Devices", short: "FA" },
            { code: "PERSONAL_AND_SKIN_CARE", label: "Skin & Personal Care", short: "SC" },
            { code: "MOTHER_AND_BABY_CARE", label: "Mother & Baby", short: "MB" }
        ]
    };

    window.MC_CONFIG.getCategoryLabel = function (code) {
        var found = window.MC_CONFIG.CATEGORIES.find(function (c) { return c.code === code; });
        return found ? found.label : (code || "Other").replace(/_/g, " ");
    };
})(window);
