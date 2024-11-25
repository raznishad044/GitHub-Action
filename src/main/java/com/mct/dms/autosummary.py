from transformers import pipeline
import sys
import json

# Initialize the Hugging Face summarization pipeline (BART)
summarizer = pipeline("summarization", model="facebook/bart-large-cnn")

def summarize(text):
    try:
        print("Summarizing the following text:\n", text)  # Log input text
        summary = summarizer(text, max_length=50, min_length=10, do_sample=False)
        print("Summary generated:", summary)  # Log output summary
        return summary[0]['summary_text']
    except Exception as e:
        print(f"Error during summarization: {e}")
        return "Error occurred during summarization."


if __name__ == "__main__":
    # Capture input text (from Java or Postman)
    input_text = sys.stdin.read()

    # Summarize the text
    summary = summarize(input_text)

    # Return summary in JSON format
    response = {
        'summary': summary
    }
    print(json.dumps(response))
