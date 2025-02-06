import base64

def decode_base64_signature(base64_signature):
    """
    Decodes a Base64-encoded digital signature and prints it in hexadecimal format.

    :param base64_signature: The Base64-encoded digital signature string.
    """
    try:
        # Decode the Base64 signature
        decoded_signature = base64.b64decode(base64_signature)

        # Print the decoded signature as a hexadecimal string
        print("Hexadecimal representation of the digital signature:")
        print(decoded_signature.hex())
    except Exception as e:
        print(f"Error decoding Base64 signature: {e}")

if __name__ == "__main__":
    # Example Base64 signature (replace with actual signature)
    example_base64_signature = "your_base64_signature_here"

    # Decode and print the signature
    decode_base64_signature(example_base64_signature)