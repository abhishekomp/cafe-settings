# Converting Markdown to PDF

This guide explains multiple ways to convert the project documentation to PDF format.

---

## Method 1: Using Pandoc (Recommended) ⭐

### Installation

**macOS:**
```bash
brew install pandoc
brew install basictex  # For better PDF quality
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt-get update
sudo apt-get install pandoc texlive-xetex texlive-fonts-recommended
```

**Windows:**
Download and install from:
- Pandoc: https://pandoc.org/installing.html
- MiKTeX: https://miktex.org/download

### Convert README to PDF

**Basic conversion:**
```bash
pandoc README.md -o README.pdf
```

**With table of contents and better formatting:**
```bash
pandoc README.md -o README.pdf \
  --pdf-engine=xelatex \
  --toc \
  --toc-depth=3 \
  --number-sections \
  -V geometry:margin=1in \
  -V fontsize=11pt \
  -V colorlinks=true
```

**Convert all documentation files:**
```bash
# Individual files
pandoc README.md -o docs/README.pdf --pdf-engine=xelatex --toc -V geometry:margin=1in
pandoc ARCHITECTURE.md -o docs/ARCHITECTURE.pdf --pdf-engine=xelatex --toc -V geometry:margin=1in
pandoc QUICK_START.md -o docs/QUICK_START.pdf --pdf-engine=xelatex --toc -V geometry:margin=1in

# Combined documentation
pandoc README.md ARCHITECTURE.md QUICK_START.md -o docs/Complete_Documentation.pdf \
  --pdf-engine=xelatex \
  --toc \
  --toc-depth=3 \
  --number-sections \
  -V geometry:margin=1in \
  -V fontsize=11pt \
  -V colorlinks=true \
  -V linkcolor=blue \
  -V urlcolor=blue
```

---

## Method 2: Using VS Code Extension

### Installation

1. Open Visual Studio Code
2. Go to Extensions (⌘+Shift+X on macOS, Ctrl+Shift+X on Windows/Linux)
3. Search for "Markdown PDF"
4. Install the extension by `yzane`

### Convert to PDF

1. Open any `.md` file (e.g., `README.md`)
2. Right-click in the editor
3. Select "Markdown PDF: Export (pdf)"
4. PDF will be saved in the same directory

### Configuration (Optional)

Add to your VS Code `settings.json`:
```json
{
  "markdown-pdf.format": "A4",
  "markdown-pdf.displayHeaderFooter": true,
  "markdown-pdf.headerTemplate": "<div style='font-size: 9px; margin-left: 1cm;'>Cafe Settings Documentation</div>",
  "markdown-pdf.footerTemplate": "<div style='font-size: 9px; margin: 0 auto;'><span class='pageNumber'></span>/<span class='totalPages'></span></div>",
  "markdown-pdf.margin": {
    "top": "1.5cm",
    "bottom": "1.5cm",
    "left": "1cm",
    "right": "1cm"
  }
}
```

---

## Method 3: Using grip + wkhtmltopdf

### Installation

**macOS:**
```bash
pip3 install grip
brew install wkhtmltopdf
```

**Linux:**
```bash
pip3 install grip
sudo apt-get install wkhtmltopdf
```

**Windows:**
```bash
pip install grip
# Download wkhtmltopdf from: https://wkhtmltopdf.org/downloads.html
```

### Convert to PDF

```bash
# Convert README
grip README.md --export README.html
wkhtmltopdf README.html README.pdf

# Clean up HTML
rm README.html

# Or in one line:
grip README.md --export - | wkhtmltopdf - README.pdf
```

**With custom styling:**
```bash
wkhtmltopdf \
  --enable-local-file-access \
  --margin-top 20mm \
  --margin-bottom 20mm \
  --margin-left 15mm \
  --margin-right 15mm \
  --print-media-type \
  README.html README.pdf
```

---

## Method 4: Using Online Tools

### Option A: Markdown to PDF
1. Visit: https://www.markdowntopdf.com/
2. Copy and paste markdown content OR upload `.md` file
3. Click "Convert"
4. Download PDF

### Option B: Dillinger
1. Visit: https://dillinger.io/
2. Paste markdown content
3. Click "Export As" → "PDF"

### Option C: StackEdit
1. Visit: https://stackedit.io/
2. Create new document
3. Paste markdown content
4. Menu → Export to disk → As PDF

---

## Method 5: Using Docker (No local installation)

### Create a Dockerfile

```dockerfile
FROM pandoc/latex:latest
WORKDIR /docs
COPY *.md ./
RUN pandoc README.md -o README.pdf \
    --pdf-engine=xelatex \
    --toc \
    -V geometry:margin=1in
```

### Build and run:

```bash
docker build -t md-to-pdf .
docker run --rm -v $(pwd):/docs md-to-pdf
```

---

## Method 6: Using GitHub Actions (Automated)

Create `.github/workflows/generate-pdf.yml`:

```yaml
name: Generate PDF Documentation

on:
  push:
    paths:
      - '**.md'
  workflow_dispatch:

jobs:
  build-pdf:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Install Pandoc
        run: |
          sudo apt-get update
          sudo apt-get install -y pandoc texlive-xetex
      
      - name: Convert to PDF
        run: |
          mkdir -p docs
          pandoc README.md -o docs/README.pdf \
            --pdf-engine=xelatex \
            --toc \
            -V geometry:margin=1in
      
      - name: Upload PDF
        uses: actions/upload-artifact@v3
        with:
          name: documentation-pdf
          path: docs/*.pdf
```

---

## Batch Script for All Files

### For macOS/Linux (bash)

Create `generate-pdfs.sh`:
```bash
#!/bin/bash

# Create output directory
mkdir -p docs/pdf

# Convert individual files
for file in *.md; do
    echo "Converting $file..."
    pandoc "$file" -o "docs/pdf/${file%.md}.pdf" \
        --pdf-engine=xelatex \
        --toc \
        --toc-depth=3 \
        --number-sections \
        -V geometry:margin=1in \
        -V fontsize=11pt \
        -V colorlinks=true \
        -V linkcolor=blue
done

# Create combined documentation
echo "Creating combined documentation..."
pandoc README.md ARCHITECTURE.md QUICK_START.md \
    -o docs/pdf/Complete_Documentation.pdf \
    --pdf-engine=xelatex \
    --toc \
    --toc-depth=3 \
    --number-sections \
    -V geometry:margin=1in \
    -V fontsize=11pt \
    -V colorlinks=true

echo "PDF generation complete! Check docs/pdf/ directory"
```

Make it executable and run:
```bash
chmod +x generate-pdfs.sh
./generate-pdfs.sh
```

### For Windows (PowerShell)

Create `generate-pdfs.ps1`:
```powershell
# Create output directory
New-Item -ItemType Directory -Force -Path docs\pdf

# Convert individual files
Get-ChildItem -Filter *.md | ForEach-Object {
    Write-Host "Converting $($_.Name)..."
    $outputName = $_.BaseName + ".pdf"
    pandoc $_.Name -o "docs\pdf\$outputName" `
        --pdf-engine=xelatex `
        --toc `
        --toc-depth=3 `
        --number-sections `
        -V geometry:margin=1in `
        -V fontsize=11pt `
        -V colorlinks=true
}

# Create combined documentation
Write-Host "Creating combined documentation..."
pandoc README.md ARCHITECTURE.md QUICK_START.md `
    -o docs\pdf\Complete_Documentation.pdf `
    --pdf-engine=xelatex `
    --toc `
    --toc-depth=3 `
    --number-sections `
    -V geometry:margin=1in `
    -V fontsize=11pt `
    -V colorlinks=true

Write-Host "PDF generation complete! Check docs\pdf\ directory"
```

Run:
```powershell
.\generate-pdfs.ps1
```

---

## Custom Styling with CSS

Create `style.css`:
```css
body {
    font-family: 'Arial', sans-serif;
    line-height: 1.6;
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
}

h1 {
    color: #2c3e50;
    border-bottom: 3px solid #3498db;
    padding-bottom: 10px;
}

h2 {
    color: #34495e;
    border-bottom: 1px solid #bdc3c7;
    padding-bottom: 5px;
}

code {
    background-color: #f4f4f4;
    padding: 2px 5px;
    border-radius: 3px;
}

pre {
    background-color: #2c3e50;
    color: #ecf0f1;
    padding: 15px;
    border-radius: 5px;
    overflow-x: auto;
}
```

Use with Pandoc:
```bash
pandoc README.md -o README.pdf \
    --pdf-engine=xelatex \
    --css=style.css \
    --toc \
    -V geometry:margin=1in
```

---

## Troubleshooting

### "pdflatex not found"
**Solution:** Install LaTeX distribution:
- macOS: `brew install basictex`
- Linux: `sudo apt-get install texlive-xetex`
- Windows: Install MiKTeX

### Unicode characters not displaying
**Solution:** Use XeLaTeX engine:
```bash
pandoc file.md -o file.pdf --pdf-engine=xelatex
```

### Images not showing in PDF
**Solution:** Ensure image paths are relative and accessible:
```bash
pandoc file.md -o file.pdf --resource-path=.:images
```

### Large code blocks cut off
**Solution:** Use landscape orientation for specific sections or reduce font size:
```bash
pandoc file.md -o file.pdf -V geometry:margin=0.5in -V fontsize=10pt
```

---

## Quick Reference

| Method | Pros | Cons |
|--------|------|------|
| Pandoc | Best quality, customizable, works offline | Requires installation |
| VS Code | Easy, integrated with editor | Limited customization |
| Online Tools | No installation needed | Requires internet, less control |
| Docker | Consistent environment | Requires Docker |
| GitHub Actions | Automated, versioned | Requires GitHub repo |

---

## Recommended Workflow

1. **Development:** Use VS Code extension for quick previews
2. **Final Version:** Use Pandoc with custom options for production-quality PDFs
3. **Distribution:** Create combined PDF with all documentation

---

**Happy documenting! 📄✨**

