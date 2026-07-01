import OpenAI from 'openai';

const client = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

export async function explainFailure(context: string) {
  const prompt = `You are a QA failure analyst. Explain clearly why the following test failure happened and suggest a likely fix. Return plain text only.\n\nContext:\n${context}`;
  const response = await client.responses.create({
    model: 'gpt-4.1-mini',
    input: prompt,
    max_output_tokens: 300
  });
  return response.output_text?.trim() ?? 'No explanation available.';
}
