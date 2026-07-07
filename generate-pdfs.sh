#!/bin/bash

# PDF Generation Script for Cafe Settings Documentation
# Requires: pandoc and xelatex (basictex on macOS)

set -e  # Exit on error

echo "======================================"
echo "  Cafe Settings - PDF Generator"
echo "======================================"
echo ""

# Check if pandoc is installed
if ! command -v pandoc &> /dev/null; then
    echo "❌ Error: pandoc is not installed"
    echo ""
    echo "Install with:"
    echo "  macOS:   brew install pandoc && brew install basictex"
    echo "  Linux:   sudo apt-get install pandoc texlive-xetex"
    echo "  Windows: Download from https://pandoc.org/installing.html"
    exit 1
fi

echo "✅ Pandoc found: $(pandoc --version | head -n 1)"
echo ""

# Create output directory
mkdir -p docs/pdf
echo "📁 Created output directory: docs/pdf/"
echo ""

# Define pandoc options
PANDOC_OPTS=(
    "--pdf-engine=xelatex"
    "--toc"
    "--toc-depth=3"
    "--number-sections"
    "-V" "geometry:margin=1in"
    "-V" "fontsize=11pt"
    "-V" "colorlinks=true"
    "-V" "linkcolor=blue"
    "-V" "urlcolor=blue"
)

# Function to convert a file
convert_file() {
    local input_file=$1
    local output_name=$(basename "$input_file" .md)
    local output_file="docs/pdf/${output_name}.pdf"

    echo "📄 Converting: $input_file → $output_file"

    if pandoc "$input_file" -o "$output_file" "${PANDOC_OPTS[@]}"; then
        echo "   ✅ Success"
    else
        echo "   ❌ Failed"
        return 1
    fi
}

# Convert individual files
echo "Converting individual documents..."
echo "-----------------------------------"
convert_file "README.md"
convert_file "ARCHITECTURE.md"
convert_file "QUICK_START.md"
convert_file "PDF_CONVERSION.md"
echo ""

# Create combined documentation
echo "Creating combined documentation..."
echo "-----------------------------------"
echo "📚 Merging all documents into Complete_Documentation.pdf"

if pandoc README.md ARCHITECTURE.md QUICK_START.md PDF_CONVERSION.md \
    -o docs/pdf/Complete_Documentation.pdf \
    "${PANDOC_OPTS[@]}" \
    --metadata title="Cafe Settings - Complete Documentation" \
    --metadata author="Development Team" \
    --metadata date="$(date +%Y-%m-%d)"; then
    echo "   ✅ Success"
else
    echo "   ❌ Failed"
    exit 1
fi

echo ""
echo "======================================"
echo "  ✨ PDF Generation Complete!"
echo "======================================"
echo ""
echo "Generated files:"
ls -lh docs/pdf/*.pdf | awk '{printf "  📄 %-40s %10s\n", $9, $5}'
echo ""
echo "Location: $(pwd)/docs/pdf/"
echo ""

