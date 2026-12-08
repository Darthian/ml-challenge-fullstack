import './globals.css';

export const metadata = {
  title: 'Seller Command Center',
  description: 'Live seller question dashboard'
};

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
