import os
import sys
import io
from transformers import MarianMTModel, MarianTokenizer
import langid
import nltk

# Load NLTK data path from environment variable or application properties
nltk_data_path = os.getenv('NLTK_DATA_PATH', 'C:\\Users\\Lenovo\\nltk_data')  # Default path if not set

# Ensure NLTK is looking in the correct directory
nltk.data.path.append(nltk_data_path)

# Download NLTK punctuation data for sentence tokenization if not already downloaded
try:
    nltk.download('punkt', quiet=True)
except Exception as e:
    print(f"Error downloading punkt tokenizer: {e}")

# Setting environment and standard output to handle UTF-8 encoding
os.environ['HF_HUB_DISABLE_SYMLINKS_WARNING'] = '1'
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

# The rest of your code follows...

LANGUAGE_MAP = {
    'en': 'English',
    'fr': 'French',
    'de': 'German',
    'es': 'Spanish',
    'it': 'Italian',
    'pt': 'Portuguese',
    'nl': 'Dutch',
    'ru': 'Russian',
    'zh': 'Chinese',
    'ja': 'Japanese',
    'ko': 'Korean',
    # Add more languages as needed
}

def detect_language(text):
    lang, confidence = langid.classify(text)
    language_name = LANGUAGE_MAP.get(lang, 'Unknown Language')
    return lang, language_name

def get_target_language_name(target_lang):
    return LANGUAGE_MAP.get(target_lang, 'Unknown Target Language')

# Split text into paragraphs
def split_into_paragraphs(text):
    return text.split('\n')  # Assuming paragraphs are separated by new lines

def translate_text_in_batches(text, target_lang, max_tokens=512):
    src_lang, src_lang_name = detect_language(text)
    target_lang_name = get_target_language_name(target_lang)

    print(f"Detected language: {src_lang_name} ({src_lang})")
    print(f"Target language: {target_lang_name} ({target_lang})")

    model_name = f'Helsinki-NLP/opus-mt-{src_lang}-{target_lang}'

    try:
        tokenizer = MarianTokenizer.from_pretrained(model_name)
        model = MarianMTModel.from_pretrained(model_name)
    except Exception as e:
        print(f"Error loading model {model_name}: {e}")
        return f"Error loading model for translation: {e}"

    paragraphs = split_into_paragraphs(text)
    translated_output = []
    current_batch = []

    for paragraph in paragraphs:
        paragraph = paragraph.strip()
        if not paragraph:
            continue  # Skip empty paragraphs

        current_batch.append(paragraph)

        # Translate when the batch reaches a certain size or the paragraph is too long
        if len(current_batch) >= 5 or sum(len(tokenizer(p)["input_ids"]) for p in current_batch) > max_tokens:
            inputs = tokenizer(current_batch, return_tensors="pt", padding=True, truncation=True)
            translated = model.generate(**inputs)
            translated_texts = tokenizer.batch_decode(translated, skip_special_tokens=True)
            translated_output.extend(translated_texts)
            current_batch = []  # Reset the current batch

    # Translate any remaining paragraphs
    if current_batch:
        inputs = tokenizer(current_batch, return_tensors="pt", padding=True, truncation=True)
        translated = model.generate(**inputs)
        translated_texts = tokenizer.batch_decode(translated, skip_special_tokens=True)
        translated_output.extend(translated_texts)

    return "\n".join(translated_output).strip()

def translate_text_in_chunks(text, target_lang, max_tokens=512):
    src_lang, src_lang_name = detect_language(text)
    target_lang_name = get_target_language_name(target_lang)

    print(f"Detected language: {src_lang_name} ({src_lang})")
    print(f"Target language: {target_lang_name} ({target_lang})")

    model_name = f'Helsinki-NLP/opus-mt-{src_lang}-{target_lang}'

    try:
        tokenizer = MarianTokenizer.from_pretrained(model_name)
        model = MarianMTModel.from_pretrained(model_name)
    except Exception as e:
        print(f"Error loading model {model_name}: {e}")
        return f"Error loading model for translation: {e}"

    paragraphs = split_into_paragraphs(text)

    translated_output = ""

    for paragraph in paragraphs:
        paragraph = paragraph.strip()  # Remove leading/trailing whitespace
        if not paragraph:
            continue  # Skip empty paragraphs

        tokenized_paragraph = tokenizer(paragraph, return_tensors="pt", padding=True)

        # Check if the paragraph exceeds the max token limit
        if len(tokenized_paragraph['input_ids'][0]) > max_tokens:
            print(f"Warning: The paragraph exceeds the max token limit and may be truncated: {paragraph[:50]}...")

        # Generate translation
        translated = model.generate(**tokenized_paragraph)
        translated_text = tokenizer.decode(translated[0], skip_special_tokens=True)
        translated_output += translated_text + "\n"  # Maintain paragraph separation

    return translated_output.strip()

if __name__ == "__main__":
    if len(sys.argv) != 3:
        print("Usage: python languageTranslator.py <extracted_text> <target_language>")
        sys.exit(1)

    extracted_text = sys.argv[1]
    target_language = sys.argv[2]

    if target_language not in LANGUAGE_MAP.keys():
        print("Invalid target language. Please use one of the following codes:")
        print(", ".join(LANGUAGE_MAP.keys()))
        sys.exit(1)

    # Call the batch translation method
    translated_output = translate_text_in_batches(extracted_text, target_language)

    # If you want to call the chunk translation method instead, uncomment the line below:
    # translated_output = translate_text_in_chunks(extracted_text, target_language)

    print(f"Translated Text:\n{translated_output}")



# import os
# import sys
# import io
# from transformers import MarianMTModel, MarianTokenizer
# import langid
# import nltk
#
# # Download NLTK punctuation data for sentence tokenization if not already downloaded
# try:
#     nltk.download('punkt', quiet=True)
# except Exception as e:
#     print(f"Error downloading punkt tokenizer: {e}")
#
# # Ensure NLTK is looking in the correct directory
# nltk.data.path.append(r'C:\\Users\\Lenovo\\nltk_data')  # Adjust path if necessary
#
# # Setting environment and standard output to handle UTF-8 encoding
# os.environ['HF_HUB_DISABLE_SYMLINKS_WARNING'] = '1'
# sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
#
# LANGUAGE_MAP = {
#     'en': 'English',
#     'fr': 'French',
#     'de': 'German',
#     'es': 'Spanish',
#     'it': 'Italian',
#     'pt': 'Portuguese',
#     'nl': 'Dutch',
#     'ru': 'Russian',
#     'zh': 'Chinese',
#     'ja': 'Japanese',
#     'ko': 'Korean',
#     # Add more languages as needed
# }
#
# def detect_language(text):
#     lang, confidence = langid.classify(text)
#     language_name = LANGUAGE_MAP.get(lang, 'Unknown Language')
#     return lang, language_name
#
# def get_target_language_name(target_lang):
#     return LANGUAGE_MAP.get(target_lang, 'Unknown Target Language')
#
# # Split text into sentences (with language specified)
# def split_into_sentences(text):
#     return nltk.tokenize.sent_tokenize(text, language='english')  # Specify language
#
#
# def translate_text_in_chunks(text, target_lang, max_tokens=512):
#     src_lang, src_lang_name = detect_language(text)
#     target_lang_name = get_target_language_name(target_lang)
#
#     print(f"Detected language: {src_lang_name} ({src_lang})")
#     print(f"Target language: {target_lang_name} ({target_lang})")
#
#     model_name = f'Helsinki-NLP/opus-mt-{src_lang}-{target_lang}'
#
#     try:
#         tokenizer = MarianTokenizer.from_pretrained(model_name)
#         model = MarianMTModel.from_pretrained(model_name)
#     except Exception as e:
#         print(f"Error loading model {model_name}: {e}")
#         return f"Error loading model for translation: {e}"
#
#     sentences = split_into_sentences(text)
#
#     translated_output = ""
#     current_chunk = ""
#
#     for sentence in sentences:
#         if len(tokenizer.tokenize(current_chunk + sentence)) > max_tokens:
#             inputs = tokenizer(current_chunk.strip(), return_tensors="pt", padding=True)
#             translated = model.generate(**inputs)
#             translated_output += tokenizer.decode(translated[0], skip_special_tokens=True) + " "
#             current_chunk = sentence
#         else:
#             current_chunk += " " + sentence
#
#     if current_chunk:
#         inputs = tokenizer(current_chunk.strip(), return_tensors="pt", padding=True)
#         translated = model.generate(**inputs)
#         translated_output += tokenizer.decode(translated[0], skip_special_tokens=True)
#
#     return translated_output.strip()
#
# if __name__ == "__main__":
#     if len(sys.argv) != 3:
#         print("Usage: python languageTranslator.py <extracted_text> <target_language>")
#         sys.exit(1)
#
#     extracted_text = sys.argv[1]
#     target_language = sys.argv[2]
#
#     if target_language not in LANGUAGE_MAP.keys():
#         print("Invalid target language. Please use one of the following codes:")
#         print(", ".join(LANGUAGE_MAP.keys()))
#         sys.exit(1)
#
#     translated_output = translate_text_in_chunks(extracted_text, target_language)
#
#     print(f"Translated Text: {translated_output}")
