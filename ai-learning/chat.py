
from conversation_service import ConversationService


def main():
    assistant = ConversationService()

    print("CompanyHub AI Assistant")
    print("Type 'exit' to quit.")

    while True:
        question = input("\nYou: ").strip()

        if question.lower() in {"exit", "quit"}:
            print("Goodbye.")
            break

        if not question:
            continue

        try:
            answer = assistant.ask(question)
            print(f"\nAssistant: {answer}")
        except Exception as error:
            print(
                f"\nRequest failed: "
                f"{type(error).__name__}: {error}"
            )


if __name__ == "__main__":
    main()
