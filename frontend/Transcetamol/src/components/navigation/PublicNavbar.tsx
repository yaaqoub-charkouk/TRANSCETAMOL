import { Link } from 'react-router';

export default function PublicNavbar(): React.ReactElement
{
    return (
        <nav className="bg-canvas text-ink p-4">
            <ul className="flex space-x-4 justify-center">
                <li>
                    <Link to="/" className="text-ink hover:text-primary">Home</Link>
                </li>
                <li>
                    <Link to="/" className="text-ink hover:text-primary">About</Link>
                </li>
                <li>
                    <Link to="/" className="text-ink hover:text-primary">Contact</Link>
                </li>
            </ul>
        </nav>
    );
}

