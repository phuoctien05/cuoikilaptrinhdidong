# AutoShop sample products

This file set contains 30 illustrative test records. Purchase and selling prices
are estimates for test data only; they are not verified supplier costs or current
Vietnamese retail prices. Verify product models, vehicle compatibility, and
commercial terms before using any item for real sales.

`products.sample.json` keeps SKU, estimated purchase price, and category name as
local import metadata. The importer does not write those fields into product
documents. It maps category names to existing active Firestore category IDs and
fails if a category is missing or ambiguous.

All image URLs are intentionally blank. Upload appropriately licensed product
images to AutoShop's Cloudinary account and update each record before treating
the sample catalog as sales-ready.

## Validation and import

From the project root, validate the local data without connecting to Firebase:

```powershell
node .\functions\scripts\import-test-products.js --check
```

For a Firestore preview, configure Application Default Credentials outside the
repository and set `FIREBASE_PROJECT_ID` to the intended project, then run:

```powershell
node .\functions\scripts\import-test-products.js --dry-run
```

The script only writes when run with `--apply` and when
`AUTOSHOP_CONFIRM_FIRESTORE_WRITE` exactly matches `FIREBASE_PROJECT_ID`.
Review the dry-run output and obtain explicit approval before applying it.
Existing deterministic sample document IDs are never overwritten.
